package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.AlertTriggerDialog
import com.example.ui.components.BackdateDialog
import com.example.ui.components.DataEntryModule
import com.example.ui.components.HeroProgressDashboard
import com.example.ui.components.RecentLogsModule
import com.example.ui.components.SignOffShiftDialog
import com.example.ui.components.TopStatusBar
import com.example.ui.theme.OffWhiteBackground
import com.example.viewmodel.FluidViewModel

@Composable
fun MainDashboardScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val volumeInput by viewModel.volumeInput.collectAsStateWithLifecycle()
    val selectedCharacteristic by viewModel.selectedCharacteristic.collectAsStateWithLifecycle()
    val customTimestamp by viewModel.customTimestamp.collectAsStateWithLifecycle()
    val isNumpadVisible by viewModel.isNumpadVisible.collectAsStateWithLifecycle()

    val showSignOffDialog by viewModel.showSignOffDialog.collectAsStateWithLifecycle()
    val showAdminPinDialog by viewModel.showAdminPinDialog.collectAsStateWithLifecycle()
    val showSettingsScreen by viewModel.showSettingsScreen.collectAsStateWithLifecycle()
    val showPdfExportDialog by viewModel.showPdfExportDialog.collectAsStateWithLifecycle()
    val activeAlertPrompt by viewModel.activeAlertPrompt.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val shiftSummariesForPdf by viewModel.shiftSummariesForPdf.collectAsStateWithLifecycle()

    var showBackdateDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (showSettingsScreen) {
        AdminSettingsScreen(
            settings = uiState.settings,
            caregivers = uiState.caregivers,
            retentionStatus = uiState.retentionStatus,
            onSaveSettings = { name, phone, threshold, pin, hour ->
                viewModel.updateSettings(name, phone, threshold, pin, hour)
            },
            onAddCaregiver = { name, initials ->
                viewModel.addCaregiver(name, initials)
            },
            onDeleteCaregiver = { id ->
                viewModel.deleteCaregiver(id)
            },
            onGeneratePdf = { ctx, is30Days, onDone ->
                viewModel.generatePdfReport(ctx, is30Days, onComplete = onDone)
            },
            onSharePdf = { ctx, file ->
                viewModel.sharePdf(ctx, file)
            },
            onManualClearOldLogs = {
                viewModel.manualClearOldLogs()
            },
            onTestAlertSystem = { ctx ->
                viewModel.triggerTestAlertSystem(ctx)
            },
            onClose = { viewModel.closeAdminSettings() }
        )
        return
    }

    if (showPdfExportDialog) {
        PdfReportScreen(
            settings = uiState.settings,
            shiftSummaries = shiftSummariesForPdf,
            onGeneratePdf = { ctx, is30Days, onDone ->
                viewModel.generatePdfReport(ctx, is30Days, onComplete = onDone)
            },
            onSharePdf = { ctx, file ->
                viewModel.sharePdf(ctx, file)
            },
            onClose = { viewModel.setShowPdfExportDialog(false) }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = OffWhiteBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Status Bar
            TopStatusBar(
                clientName = uiState.settings.clientName,
                shiftWindowText = uiState.shiftWindowText,
                caregivers = uiState.caregivers,
                selectedCaregiver = uiState.selectedCaregiver,
                onCaregiverSelected = { viewModel.selectCaregiver(it) },
                onAdminClick = { viewModel.setShowAdminPinDialog(true) },
                onPdfReportClick = { viewModel.setShowPdfExportDialog(true) }
            )

            // Main Content Area with tablet adaptive max width
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Shift Progress Dashboard
                    HeroProgressDashboard(
                        totalOutputMl = uiState.activeShiftTotal,
                        urineMl = uiState.activeShiftUrineSum,
                        stomaMl = uiState.activeShiftStomaSum,
                        thresholdMl = uiState.settings.alertThresholdMl,
                        firstEntryTimestamp = uiState.activeShiftFirstEntryTime,
                        durationText = uiState.activeShiftDurationText
                    )

                    // Data Entry Module (Fast one-handed numeric input)
                    DataEntryModule(
                        selectedType = selectedType,
                        volumeInput = volumeInput,
                        selectedCharacteristic = selectedCharacteristic,
                        customTimestamp = customTimestamp,
                        isNumpadVisible = isNumpadVisible,
                        onTypeSelected = { viewModel.selectType(it) },
                        onCharacteristicSelected = { viewModel.selectCharacteristic(it) },
                        onToggleNumpad = { viewModel.toggleNumpad() },
                        onNumpadDigit = { viewModel.onNumpadDigit(it) },
                        onNumpadBackspace = { viewModel.onNumpadBackspace() },
                        onNumpadClear = { viewModel.onNumpadClear() },
                        onNumpadPreset = { viewModel.onNumpadAddPreset(it) },
                        onEditTimestampClick = { showBackdateDialog = true },
                        onSaveClick = { viewModel.saveCurrentEntry(context) }
                    )

                    // Recent Logs & Shift Handover
                    RecentLogsModule(
                        recentLogs = uiState.recentLogs,
                        completedShiftSummaries = uiState.completedShiftSummaries,
                        urineSumMl = uiState.activeShiftUrineSum,
                        stomaSumMl = uiState.activeShiftStomaSum,
                        firstEntryTimestamp = uiState.activeShiftFirstEntryTime,
                        durationText = uiState.activeShiftDurationText,
                        onDeleteLog = { viewModel.deleteLog(it) },
                        onSignOffShiftClick = { viewModel.setShowSignOffDialog(true) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Admin PIN Security Dialog
    if (showAdminPinDialog) {
        AdminPinDialog(
            onDismiss = { viewModel.setShowAdminPinDialog(false) },
            onPinVerified = { viewModel.openAdminSettings() },
            onVerifyPin = { viewModel.verifyAdminPin(it) }
        )
    }

    // Sign Off Shift Dialog
    if (showSignOffDialog) {
        SignOffShiftDialog(
            totalOutputMl = uiState.activeShiftTotal,
            urineMl = uiState.activeShiftUrineSum,
            stomaMl = uiState.activeShiftStomaSum,
            thresholdMl = uiState.settings.alertThresholdMl,
            caregivers = uiState.caregivers,
            currentCaregiver = uiState.selectedCaregiver,
            firstEntryTimestamp = uiState.activeShiftFirstEntryTime,
            durationText = uiState.activeShiftDurationText,
            onConfirmSignOff = { staffName ->
                viewModel.signOffActiveShift(staffName)
            },
            onDismiss = { viewModel.setShowSignOffDialog(false) }
        )
    }

    // Backdate Timestamp Picker Dialog
    if (showBackdateDialog) {
        BackdateDialog(
            initialTimestamp = customTimestamp,
            onTimestampSelected = {
                viewModel.setCustomTimestamp(it)
                showBackdateDialog = false
            },
            onDismiss = { showBackdateDialog = false }
        )
    }

    // Threshold Alert Trigger Prompt Dialog
    activeAlertPrompt?.let { alertEvent ->
        AlertTriggerDialog(
            alertEvent = alertEvent,
            onSendSmsClick = {
                viewModel.sendParentSms(context, alertEvent)
                viewModel.dismissAlertPrompt()
            },
            onDismiss = { viewModel.dismissAlertPrompt() }
        )
    }
}
