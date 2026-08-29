package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Client_Settings")
data class ClientSettings(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "client_name") val clientName: String = "Alex Rivera",
    @ColumnInfo(name = "parent_phone") val parentPhone: String = "+1 (555) 234-5678",
    @ColumnInfo(name = "alert_threshold_ml") val alertThresholdMl: Int = 1000,
    @ColumnInfo(name = "last_pdf_export_date") val lastPdfExportDate: Long? = null,
    @ColumnInfo(name = "admin_pin") val adminPin: String = "1234",
    @ColumnInfo(name = "shift_start_hour") val shiftStartHour: Int = 8,
    @ColumnInfo(name = "shift_start_minute") val shiftStartMinute: Int = 0
)
