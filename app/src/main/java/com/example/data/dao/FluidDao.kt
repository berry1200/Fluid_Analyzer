package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import com.example.data.model.OutputLog
import com.example.data.model.Shift
import kotlinx.coroutines.flow.Flow

@Dao
interface FluidDao {
    // --- Settings ---
    @Query("SELECT * FROM Client_Settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<ClientSettings?>

    @Query("SELECT * FROM Client_Settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsDirect(): ClientSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: ClientSettings)

    @Query("UPDATE Client_Settings SET last_pdf_export_date = :timestamp WHERE id = 1")
    suspend fun updateLastPdfExportDate(timestamp: Long)

    // --- Shifts ---
    @Query("SELECT * FROM Shift WHERE is_active = 1 ORDER BY start_time DESC LIMIT 1")
    fun getActiveShift(): Flow<Shift?>

    @Query("SELECT * FROM Shift WHERE is_active = 1 ORDER BY start_time DESC LIMIT 1")
    suspend fun getActiveShiftDirect(): Shift?

    @Query("SELECT * FROM Shift WHERE id = :shiftId LIMIT 1")
    suspend fun getShiftById(shiftId: Long): Shift?

    @Query("SELECT * FROM Shift ORDER BY start_time DESC")
    fun getAllShifts(): Flow<List<Shift>>

    @Query("SELECT * FROM Shift WHERE is_active = 0 ORDER BY end_time DESC LIMIT 10")
    fun getCompletedShifts(): Flow<List<Shift>>

    @Query("SELECT * FROM Shift WHERE start_time >= :startTime AND start_time <= :endTime ORDER BY start_time ASC")
    suspend fun getShiftsInRange(startTime: Long, endTime: Long): List<Shift>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: Shift): Long

    @Update
    suspend fun updateShift(shift: Shift)

    @Query("UPDATE Shift SET alert_sent = 1 WHERE id = :shiftId")
    suspend fun markAlertSent(shiftId: Long)

    @Query("UPDATE Shift SET is_active = 0, signed_off_by = :signedOffBy, start_time = :startTime, end_time = :endTime WHERE id = :shiftId")
    suspend fun finalizeShiftSignOff(shiftId: Long, signedOffBy: String, startTime: Long, endTime: Long)

    @Query("UPDATE Shift SET is_active = 0, signed_off_by = :signedOffBy WHERE id = :shiftId")
    suspend fun signOffShift(shiftId: Long, signedOffBy: String)

    // --- Output Logs ---
    @Query("SELECT * FROM Output_Log WHERE shift_id = :shiftId ORDER BY timestamp DESC")
    fun getLogsForShift(shiftId: Long): Flow<List<OutputLog>>

    @Query("SELECT * FROM Output_Log WHERE shift_id = :shiftId ORDER BY timestamp DESC")
    suspend fun getLogsForShiftDirect(shiftId: Long): List<OutputLog>

    @Query("SELECT * FROM Output_Log ORDER BY timestamp DESC LIMIT 5")
    fun getRecentLogs(): Flow<List<OutputLog>>

    @Query("SELECT * FROM Output_Log WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp ASC")
    suspend fun getLogsInRange(startTime: Long, endTime: Long): List<OutputLog>

    @Query("SELECT COALESCE(SUM(urine_ml), 0) FROM Output_Log WHERE shift_id = :shiftId")
    fun getUrineSumForShift(shiftId: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(stoma_ml), 0) FROM Output_Log WHERE shift_id = :shiftId")
    fun getStomaSumForShift(shiftId: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(urine_ml), 0) FROM Output_Log WHERE shift_id = :shiftId")
    suspend fun getUrineSumForShiftDirect(shiftId: Long): Int

    @Query("SELECT COALESCE(SUM(stoma_ml), 0) FROM Output_Log WHERE shift_id = :shiftId")
    suspend fun getStomaSumForShiftDirect(shiftId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: OutputLog): Long

    @Query("DELETE FROM Output_Log WHERE id = :logId")
    suspend fun deleteLog(logId: Long)

    @Query("DELETE FROM Output_Log WHERE timestamp < :cutoffTimestamp")
    suspend fun deleteLogsOlderThan(cutoffTimestamp: Long): Int

    // --- Caregivers ---
    @Query("SELECT * FROM Caregiver WHERE is_active = 1 ORDER BY name ASC")
    fun getCaregivers(): Flow<List<Caregiver>>

    @Query("SELECT * FROM Caregiver WHERE is_active = 1 ORDER BY name ASC")
    suspend fun getCaregiversDirect(): List<Caregiver>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCaregiver(caregiver: Caregiver): Long

    @Query("DELETE FROM Caregiver WHERE id = :id")
    suspend fun deleteCaregiver(id: Long)
}
