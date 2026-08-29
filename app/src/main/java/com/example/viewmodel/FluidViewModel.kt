package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AlertEvent
import com.example.data.FluidRepository
import com.example.data.RetentionStatus
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import com.example.data.model.OutputLog
import com.example.data.model.Shift
import com.example.data.model.ShiftSummary
import com.example.pdf.PdfReportGenerator
import com.example.service.AlertManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class BaseDataTuple(
    val settings: ClientSettings,
    val activeShift: Shift?,
    val recentLogs: List<OutputLog>,
    val caregivers: List<Caregiver>
)

data class FluidUiState(
    val settings: ClientSettings = ClientSettings(),
    val activeShift: Shift? = null,
    val activeShiftUrineSum: Int = 0,
    val activeShiftStomaSum: Int = 0,
    val activeShiftTotal: Int = 0,
    val activeShiftFirstEntryTime: Long? = null,
    val activeShiftLastEntryTime: Long? = null,
    val activeShiftDurationText: String = "0m",
    val recentLogs: List<OutputLog> = emptyList(),
    val completedShiftSummaries: List<ShiftSummary> = emptyList(),
    val caregivers: List<Caregiver> = emptyList(),
    val selectedCaregiver: Caregiver? = null,
    val retentionStatus: RetentionStatus = RetentionStatus(null, false, 0),
    val shiftWindowText: String = "",
    val isLoading: Boolean = false
)

class FluidViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FluidRepository

    // Form Entry State
    private val _selectedType = MutableStateFlow("Urine")
    val selectedType: StateFlow<String> = _selectedType.asStateFlow()

    private val _volumeInput = MutableStateFlow("")
    val volumeInput: StateFlow<String> = _volumeInput.asStateFlow()

    private val _selectedCharacteristic = MutableStateFlow("Pale Yellow")
    val selectedCharacteristic: StateFlow<String> = _selectedCharacteristic.asStateFlow()

    private val _customTimestamp = MutableStateFlow<Long?>(null)
    val customTimestamp: StateFlow<Long?> = _customTimestamp.asStateFlow()

    private val _isNumpadVisible = MutableStateFlow(false)
    val isNumpadVisible: StateFlow<Boolean> = _isNumpadVisible.asStateFlow()

    private val _selectedCaregiver = MutableStateFlow<Caregiver?>(null)
    val selectedCaregiver: StateFlow<Caregiver?> = _selectedCaregiver.asStateFlow()

    // Modals & UI Controls
    private val _activeAlertPrompt = MutableStateFlow<AlertEvent?>(null)
    val activeAlertPrompt: StateFlow<AlertEvent?> = _activeAlertPrompt.asStateFlow()

    private val _showSignOffDialog = MutableStateFlow(false)
    val showSignOffDialog: StateFlow<Boolean> = _showSignOffDialog.asStateFlow()

    private val _showAdminPinDialog = MutableStateFlow(false)
    val showAdminPinDialog: StateFlow<Boolean> = _showAdminPinDialog.asStateFlow()

    private val _showSettingsScreen = MutableStateFlow(false)
    val showSettingsScreen: StateFlow<Boolean> = _showSettingsScreen.asStateFlow()

    private val _showPdfExportDialog = MutableStateFlow(false)
    val showPdfExportDialog: StateFlow<Boolean> = _showPdfExportDialog.asStateFlow()

    private val _generatedPdfFile = MutableStateFlow<File?>(null)
    val generatedPdfFile: StateFlow<File?> = _generatedPdfFile.asStateFlow()

    private val _isGeneratingPdf = MutableStateFlow(false)
    val isGeneratingPdf: StateFlow<Boolean> = _isGeneratingPdf.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _retentionStatus = MutableStateFlow(RetentionStatus(null, false, 0))
    val retentionStatus: StateFlow<RetentionStatus> = _retentionStatus.asStateFlow()

    private val _completedShiftSummaries = MutableStateFlow<List<ShiftSummary>>(emptyList())
    val completedShiftSummaries: StateFlow<List<ShiftSummary>> = _completedShiftSummaries.asStateFlow()

    private val _shiftSummariesForPdf = MutableStateFlow<List<ShiftSummary>>(emptyList())
    val shiftSummariesForPdf: StateFlow<List<ShiftSummary>> = _shiftSummariesForPdf.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = FluidRepository(db.fluidDao())

        viewModelScope.launch {
            repository.ensureActiveShift()
            val deletedCount = repository.evaluateStartupDataRetention()
            if (deletedCount > 0) {
                _snackbarMessage.value = "Data Retention: Cleaned $deletedCount log(s) older than 30 days."
            }
            refreshRetentionStatus()
            loadShiftSummariesForReport()
        }
    }

    private val _baseDataFlow = combine(
        repository.settings,
        repository.activeShift,
        repository.recentLogs,
        repository.caregivers
    ) { settings, activeShift, recentLogs, caregivers ->
        BaseDataTuple(settings ?: ClientSettings(), activeShift, recentLogs, caregivers)
    }

    val uiState: StateFlow<FluidUiState> = combine(
        _baseDataFlow,
        _selectedCaregiver,
        _retentionStatus,
        _completedShiftSummaries
    ) { (settings, activeShift, recentLogs, caregivers), selectedCg, retention, completedSummaries ->
        // Auto-select initial caregiver if not set
        if (selectedCg == null && caregivers.isNotEmpty()) {
            _selectedCaregiver.value = caregivers.first()
        }

        val firstEntry = recentLogs.minOfOrNull { it.timestamp }
        val lastEntry = recentLogs.maxOfOrNull { it.timestamp }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US)

        val windowText = if (firstEntry != null) {
            val startStr = timeFmt.format(Date(firstEntry))
            val nowStr = timeFmt.format(Date())
            val durationMs = (System.currentTimeMillis() - firstEntry).coerceAtLeast(0L)
            val hrs = durationMs / (1000 * 60 * 60)
            val mins = (durationMs % (1000 * 60 * 60)) / (1000 * 60)
            val durStr = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
            "Active Session: $startStr → $nowStr ($durStr)"
        } else if (activeShift != null) {
            "Active Session: Starting with first entry"
        } else {
            "Flexible Active Shift"
        }

        val durationText = if (firstEntry != null) {
            val durationMs = (System.currentTimeMillis() - firstEntry).coerceAtLeast(0L)
            val hrs = durationMs / (1000 * 60 * 60)
            val mins = (durationMs % (1000 * 60 * 60)) / (1000 * 60)
            if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
        } else {
            "0m"
        }

        FluidUiState(
            settings = settings,
            activeShift = activeShift,
            recentLogs = recentLogs,
            completedShiftSummaries = completedSummaries,
            caregivers = caregivers,
            selectedCaregiver = selectedCg ?: caregivers.firstOrNull(),
            retentionStatus = retention,
            activeShiftFirstEntryTime = firstEntry,
            activeShiftLastEntryTime = lastEntry,
            activeShiftDurationText = durationText,
            shiftWindowText = windowText
        )
    }.combine(
        repository.activeShift.flatMapLatest { shift ->
            if (shift != null) {
                combine(
                    repository.getUrineSum(shift.id),
                    repository.getStomaSum(shift.id)
                ) { urine, stoma -> Pair(urine, stoma) }
            } else {
                flowOf(Pair(0, 0))
            }
        }
    ) { baseState, sums ->
        val urineSum = sums.first
        val stomaSum = sums.second
        val totalSum = urineSum + stomaSum
        baseState.copy(
            activeShiftUrineSum = urineSum,
            activeShiftStomaSum = stomaSum,
            activeShiftTotal = totalSum
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FluidUiState(isLoading = true)
    )

    fun selectType(type: String) {
        _selectedType.value = type
        if (type == "Urine") {
            _selectedCharacteristic.value = "Pale Yellow"
        } else {
            _selectedCharacteristic.value = "Liquid"
        }
    }

    fun selectCharacteristic(characteristic: String) {
        _selectedCharacteristic.value = characteristic
    }

    fun toggleNumpad(show: Boolean? = null) {
        _isNumpadVisible.value = show ?: !_isNumpadVisible.value
    }

    fun onNumpadDigit(digit: String) {
        if (_volumeInput.value.length < 5) {
            _volumeInput.value += digit
        }
    }

    fun onNumpadBackspace() {
        if (_volumeInput.value.isNotEmpty()) {
            _volumeInput.value = _volumeInput.value.dropLast(1)
        }
    }

    fun onNumpadClear() {
        _volumeInput.value = ""
    }

    fun onNumpadAddPreset(presetAmount: Int) {
        val current = _volumeInput.value.toIntOrNull() ?: 0
        val next = current + presetAmount
        _volumeInput.value = next.toString()
    }

    fun setCustomTimestamp(timestamp: Long?) {
        _customTimestamp.value = timestamp
    }

    fun selectCaregiver(caregiver: Caregiver) {
        _selectedCaregiver.value = caregiver
    }

    fun saveCurrentEntry(context: Context) {
        val volume = _volumeInput.value.toIntOrNull()
        if (volume == null || volume <= 0) {
            _snackbarMessage.value = "Please enter a valid volume amount (ml)."
            return
        }

        val cg = _selectedCaregiver.value?.name ?: "Sarah J."
        val type = _selectedType.value
        val char = _selectedCharacteristic.value
        val customTime = _customTimestamp.value

        viewModelScope.launch {
            val alertEvent = repository.saveOutputLog(
                type = type,
                amountMl = volume,
                characteristic = char,
                caregiverName = cg,
                customTimestamp = customTime
            )

            // Reset Form
            _volumeInput.value = ""
            _customTimestamp.value = null
            _isNumpadVisible.value = false
            _snackbarMessage.value = "$type entry ($volume ml) saved successfully."

            if (alertEvent != null) {
                _activeAlertPrompt.value = alertEvent
                // Trigger Alarm Notification and Haptic Vibration
                AlertManager.triggerLocalAlertNotification(
                    context = context,
                    clientName = alertEvent.clientName,
                    totalMl = alertEvent.currentTotalMl,
                    thresholdMl = alertEvent.thresholdMl
                )
            }
            refreshRetentionStatus()
            loadShiftSummariesForReport()
        }
    }

    fun deleteLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteLog(logId)
            _snackbarMessage.value = "Entry deleted."
            loadShiftSummariesForReport()
        }
    }

    fun signOffActiveShift(caregiverName: String) {
        viewModelScope.launch {
            repository.signOffShift(caregiverName)
            _showSignOffDialog.value = false
            _snackbarMessage.value = "Shift signed off by $caregiverName. New shift counter active."
            loadShiftSummariesForReport()
        }
    }

    fun verifyAdminPin(enteredPin: String): Boolean {
        val currentPin = uiState.value.settings.adminPin
        return enteredPin == currentPin
    }

    fun openAdminSettings() {
        _showSettingsScreen.value = true
        _showAdminPinDialog.value = false
    }

    fun closeAdminSettings() {
        _showSettingsScreen.value = false
    }

    fun setShowAdminPinDialog(show: Boolean) {
        _showAdminPinDialog.value = show
    }

    fun setShowSignOffDialog(show: Boolean) {
        _showSignOffDialog.value = show
    }

    fun setShowPdfExportDialog(show: Boolean) {
        _showPdfExportDialog.value = show
        if (show) {
            loadShiftSummariesForReport()
        }
    }

    fun dismissAlertPrompt() {
        _activeAlertPrompt.value = null
    }

    fun sendParentSms(context: Context, alertEvent: AlertEvent) {
        try {
            val intent = AlertManager.createSmsIntent(alertEvent.parentPhone, alertEvent.message)
            context.startActivity(intent)
        } catch (e: Exception) {
            _snackbarMessage.value = "Could not launch SMS app: ${e.message}"
        }
    }

    fun triggerTestAlertSystem(context: Context) {
        val settings = uiState.value.settings
        AlertManager.triggerLocalAlertNotification(
            context = context,
            clientName = "${settings.clientName} (DIAGNOSTIC TEST)",
            totalMl = 1050,
            thresholdMl = settings.alertThresholdMl
        )
        val testSms = "DIAGNOSTIC TEST: ${settings.clientName}'s fluid monitor alert system is operating normally. Alert threshold: ${settings.alertThresholdMl}ml."
        val intent = AlertManager.createSmsIntent(settings.parentPhone, testSms)
        try {
            context.startActivity(intent)
            _snackbarMessage.value = "Diagnostic alarm triggered & test SMS drafted."
        } catch (e: Exception) {
            _snackbarMessage.value = "Diagnostic alarm sounded, but SMS intent failed: ${e.message}"
        }
    }

    fun updateSettings(
        clientName: String,
        parentPhone: String,
        alertThresholdMl: Int,
        adminPin: String,
        shiftStartHour: Int
    ) {
        viewModelScope.launch {
            val updated = uiState.value.settings.copy(
                clientName = clientName.trim(),
                parentPhone = parentPhone.trim(),
                alertThresholdMl = alertThresholdMl,
                adminPin = adminPin.trim(),
                shiftStartHour = shiftStartHour
            )
            repository.saveSettings(updated)
            _snackbarMessage.value = "Settings updated successfully."
        }
    }

    fun addCaregiver(name: String, initials: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val cleanInitials = if (initials.isNotBlank()) initials.uppercase() else name.take(2).uppercase()
            repository.addCaregiver(name.trim(), cleanInitials)
            _snackbarMessage.value = "Caregiver $name added to roster."
        }
    }

    fun deleteCaregiver(id: Long) {
        viewModelScope.launch {
            repository.deleteCaregiver(id)
            _snackbarMessage.value = "Caregiver removed."
        }
    }

    fun manualClearOldLogs() {
        viewModelScope.launch {
            val count = repository.manualClearOldData()
            _snackbarMessage.value = "Manual cleanup completed: $count log(s) erased."
            refreshRetentionStatus()
            loadShiftSummariesForReport()
        }
    }

    fun generatePdfReport(
        context: Context,
        isLast30Days: Boolean,
        customStart: Long? = null,
        customEnd: Long? = null,
        onComplete: (File) -> Unit
    ) {
        viewModelScope.launch {
            _isGeneratingPdf.value = true
            val now = System.currentTimeMillis()
            val startTime = if (isLast30Days) {
                now - (30L * 24 * 60 * 60 * 1000L)
            } else {
                customStart ?: (now - (30L * 24 * 60 * 60 * 1000L))
            }
            val endTime = if (isLast30Days) now else (customEnd ?: now)

            val summaries = repository.getShiftSummariesInRange(startTime, endTime)
            val settings = repository.getSettingsDirect()

            val pdfFile = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateReport(
                    context = context,
                    settings = settings,
                    shiftSummaries = summaries,
                    startDate = startTime,
                    endDate = endTime
                )
            }

            repository.updateLastPdfExportDate(System.currentTimeMillis())
            refreshRetentionStatus()

            _generatedPdfFile.value = pdfFile
            _isGeneratingPdf.value = false
            _snackbarMessage.value = "PDF Report generated and saved locally."
            onComplete(pdfFile)
        }
    }

    fun sharePdf(context: Context, pdfFile: File) {
        try {
            val uri = PdfReportGenerator.getShareableUri(context, pdfFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Fluid Output Report - ${uiState.value.settings.clientName}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(shareIntent, "Share PDF Report to Doctor / Parents").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            _snackbarMessage.value = "Could not open share sheet: ${e.message}"
        }
    }

    private fun refreshRetentionStatus() {
        viewModelScope.launch {
            _retentionStatus.value = repository.checkRetentionStatus()
        }
    }

    fun loadShiftSummariesForReport() {
        viewModelScope.launch {
            _shiftSummariesForPdf.value = repository.getAllShiftSummaries()
            _completedShiftSummaries.value = repository.getRecentCompletedSummaries()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
