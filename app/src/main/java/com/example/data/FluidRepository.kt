package com.example.data

import com.example.data.dao.FluidDao
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import com.example.data.model.OutputLog
import com.example.data.model.Shift
import com.example.data.model.ShiftSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.Calendar

data class AlertEvent(
    val clientName: String,
    val parentPhone: String,
    val currentTotalMl: Int,
    val thresholdMl: Int,
    val shiftId: Long,
    val message: String
)

data class RetentionStatus(
    val lastExportDate: Long?,
    val isSafetyLockActive: Boolean, // True if last export is null or > 30 days old
    val daysSinceLastExport: Long?,
    val logsOlderThan30DaysCount: Int = 0
)

class FluidRepository(private val dao: FluidDao) {

    val settings: Flow<ClientSettings?> = dao.getSettings()
    val activeShift: Flow<Shift?> = dao.getActiveShift()
    val recentLogs: Flow<List<OutputLog>> = dao.getRecentLogs()
    val caregivers: Flow<List<Caregiver>> = dao.getCaregivers()
    val allShifts: Flow<List<Shift>> = dao.getAllShifts()

    suspend fun getSettingsDirect(): ClientSettings {
        return withContext(Dispatchers.IO) {
            dao.getSettingsDirect() ?: ClientSettings()
        }
    }

    suspend fun saveSettings(settings: ClientSettings) {
        withContext(Dispatchers.IO) {
            dao.saveSettings(settings)
        }
    }

    suspend fun ensureActiveShift(): Shift {
        return withContext(Dispatchers.IO) {
            val settings = dao.getSettingsDirect() ?: ClientSettings()
            val currentActive = dao.getActiveShiftDirect()
            val now = System.currentTimeMillis()

            if (currentActive != null) {
                // Check if shift window has expired (e.g. past 08:00 AM the next day)
                if (now >= currentActive.endTime) {
                    // Auto-freeze previous shift at 07:59 AM to prevent data overlap
                    dao.signOffShift(currentActive.id, "Auto-Rollover (07:59)")
                    
                    // Create new active shift starting at previous end time
                    val nextStart = currentActive.endTime
                    val nextEnd = nextStart + (24 * 60 * 60 * 1000L)
                    val newShiftId = dao.insertShift(
                        Shift(
                            startTime = nextStart,
                            endTime = nextEnd,
                            isActive = true,
                            alertSent = false
                        )
                    )
                    return@withContext dao.getShiftById(newShiftId)!!
                }
                return@withContext currentActive
            }

            // If no active shift exists, calculate the current 24h shift start
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, settings.shiftStartHour)
            cal.set(Calendar.MINUTE, settings.shiftStartMinute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)

            if (now < cal.timeInMillis) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            val startTime = cal.timeInMillis
            val endTime = startTime + (24 * 60 * 60 * 1000L)

            val newShiftId = dao.insertShift(
                Shift(
                    startTime = startTime,
                    endTime = endTime,
                    isActive = true,
                    alertSent = false
                )
            )
            dao.getShiftById(newShiftId)!!
        }
    }

    fun getLogsForShift(shiftId: Long): Flow<List<OutputLog>> = dao.getLogsForShift(shiftId)

    fun getUrineSum(shiftId: Long): Flow<Int> = dao.getUrineSumForShift(shiftId)

    fun getStomaSum(shiftId: Long): Flow<Int> = dao.getStomaSumForShift(shiftId)

    suspend fun saveOutputLog(
        type: String,
        amountMl: Int,
        characteristic: String,
        caregiverName: String,
        customTimestamp: Long? = null
    ): AlertEvent? {
        return withContext(Dispatchers.IO) {
            val shift = ensureActiveShift()
            val timestamp = customTimestamp ?: System.currentTimeMillis()

            val log = if (type == "Urine") {
                OutputLog(
                    shiftId = shift.id,
                    timestamp = timestamp,
                    urineMl = amountMl,
                    urineColor = characteristic,
                    stomaMl = 0,
                    stomaType = "",
                    caregiverName = caregiverName,
                    type = "Urine"
                )
            } else {
                OutputLog(
                    shiftId = shift.id,
                    timestamp = timestamp,
                    urineMl = 0,
                    urineColor = "",
                    stomaMl = amountMl,
                    stomaType = characteristic,
                    caregiverName = caregiverName,
                    type = "Stoma"
                )
            }

            dao.insertLog(log)

            // Re-evaluate Shift Sum
            val urineSum = dao.getUrineSumForShiftDirect(shift.id)
            val stomaSum = dao.getStomaSumForShiftDirect(shift.id)
            val combinedTotal = urineSum + stomaSum

            val settings = dao.getSettingsDirect() ?: ClientSettings()
            val threshold = settings.alertThresholdMl

            // Threshold Rule: >1000ml per 24h Shift (or >= threshold)
            if (combinedTotal >= threshold && !shift.alertSent) {
                dao.markAlertSent(shift.id)
                val alertMsg = "ALERT: ${settings.clientName}'s fluid output for the current shift has reached ${combinedTotal}ml, exceeding the ${threshold}ml threshold limit."
                return@withContext AlertEvent(
                    clientName = settings.clientName,
                    parentPhone = settings.parentPhone,
                    currentTotalMl = combinedTotal,
                    thresholdMl = threshold,
                    shiftId = shift.id,
                    message = alertMsg
                )
            }
            return@withContext null
        }
    }

    suspend fun deleteLog(logId: Long) {
        withContext(Dispatchers.IO) {
            dao.deleteLog(logId)
        }
    }

    suspend fun signOffShift(signedOffBy: String) {
        withContext(Dispatchers.IO) {
            val active = ensureActiveShift()
            val logs = dao.getLogsForShiftDirect(active.id)
            val now = System.currentTimeMillis()
            val effectiveStart = if (logs.isNotEmpty()) logs.minOf { it.timestamp } else active.startTime
            val effectiveEnd = now

            dao.finalizeShiftSignOff(
                shiftId = active.id,
                signedOffBy = signedOffBy,
                startTime = effectiveStart,
                endTime = effectiveEnd
            )

            // Start new flexible shift starting right now
            val nextEnd = now + (24 * 60 * 60 * 1000L)
            dao.insertShift(
                Shift(
                    startTime = now,
                    endTime = nextEnd,
                    isActive = true,
                    alertSent = false
                )
            )
        }
    }

    suspend fun getRecentCompletedSummaries(): List<ShiftSummary> {
        return withContext(Dispatchers.IO) {
            val completedShifts = dao.getCompletedShifts().firstOrNull() ?: emptyList()
            completedShifts.map { shift ->
                val logs = dao.getLogsForShiftDirect(shift.id)
                val urineSum = logs.filter { it.type == "Urine" }.sumOf { it.urineMl }
                val stomaSum = logs.filter { it.type == "Stoma" }.sumOf { it.stomaMl }
                ShiftSummary(
                    shift = shift,
                    totalUrineMl = urineSum,
                    totalStomaMl = stomaSum,
                    totalOutputMl = urineSum + stomaSum,
                    logs = logs
                )
            }
        }
    }

    suspend fun addCaregiver(name: String, initials: String) {
        withContext(Dispatchers.IO) {
            dao.insertCaregiver(
                Caregiver(name = name, initials = initials, isActive = true)
            )
        }
    }

    suspend fun deleteCaregiver(id: Long) {
        withContext(Dispatchers.IO) {
            dao.deleteCaregiver(id)
        }
    }

    suspend fun updateLastPdfExportDate(timestamp: Long = System.currentTimeMillis()) {
        withContext(Dispatchers.IO) {
            dao.updateLastPdfExportDate(timestamp)
        }
    }

    suspend fun checkRetentionStatus(): RetentionStatus {
        return withContext(Dispatchers.IO) {
            val settings = dao.getSettingsDirect() ?: ClientSettings()
            val now = System.currentTimeMillis()
            val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000L

            val lastExport = settings.lastPdfExportDate
            val isSafetyLockActive = if (lastExport == null) {
                true
            } else {
                (now - lastExport) > thirtyDaysMs
            }

            val daysSinceLastExport = lastExport?.let {
                ((now - it) / (24 * 60 * 60 * 1000L)).coerceAtLeast(0)
            }

            RetentionStatus(
                lastExportDate = lastExport,
                isSafetyLockActive = isSafetyLockActive,
                daysSinceLastExport = daysSinceLastExport
            )
        }
    }

    suspend fun evaluateStartupDataRetention(): Int {
        return withContext(Dispatchers.IO) {
            val settings = dao.getSettingsDirect() ?: ClientSettings()
            val now = System.currentTimeMillis()
            val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000L
            val cutoff = now - thirtyDaysMs

            val lastExport = settings.lastPdfExportDate
            // Protocol: IF current_date - log.timestamp > 30 days AND current_date - last_pdf_export_date < 30 days
            // Safety Lock: Data older than 30 days will NOT be deleted if PDF export hasn't been executed in last 30 days.
            if (lastExport != null && (now - lastExport) <= thirtyDaysMs) {
                return@withContext dao.deleteLogsOlderThan(cutoff)
            }
            return@withContext 0
        }
    }

    suspend fun manualClearOldData(): Int {
        return withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000L
            val cutoff = now - thirtyDaysMs
            dao.deleteLogsOlderThan(cutoff)
        }
    }

    suspend fun getShiftSummariesInRange(startTime: Long, endTime: Long): List<ShiftSummary> {
        return withContext(Dispatchers.IO) {
            val shifts = dao.getShiftsInRange(startTime, endTime)
            shifts.map { shift ->
                val logs = dao.getLogsForShiftDirect(shift.id)
                val urineSum = logs.filter { it.type == "Urine" }.sumOf { it.urineMl }
                val stomaSum = logs.filter { it.type == "Stoma" }.sumOf { it.stomaMl }
                ShiftSummary(
                    shift = shift,
                    totalUrineMl = urineSum,
                    totalStomaMl = stomaSum,
                    totalOutputMl = urineSum + stomaSum,
                    logs = logs
                )
            }
        }
    }

    suspend fun getAllShiftSummaries(): List<ShiftSummary> {
        return withContext(Dispatchers.IO) {
            val shifts = dao.getAllShifts().firstOrNull() ?: emptyList()
            shifts.map { shift ->
                val logs = dao.getLogsForShiftDirect(shift.id)
                val urineSum = logs.filter { it.type == "Urine" }.sumOf { it.urineMl }
                val stomaSum = logs.filter { it.type == "Stoma" }.sumOf { it.stomaMl }
                ShiftSummary(
                    shift = shift,
                    totalUrineMl = urineSum,
                    totalStomaMl = stomaSum,
                    totalOutputMl = urineSum + stomaSum,
                    logs = logs
                )
            }
        }
    }
}
