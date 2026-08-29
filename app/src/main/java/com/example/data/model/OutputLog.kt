package com.example.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Output_Log",
    foreignKeys = [
        ForeignKey(
            entity = Shift::class,
            parentColumns = ["id"],
            childColumns = ["shift_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("shift_id"), Index("timestamp")]
)
data class OutputLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "shift_id") val shiftId: Long,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "urine_ml") val urineMl: Int = 0,
    @ColumnInfo(name = "urine_color") val urineColor: String = "",
    @ColumnInfo(name = "stoma_ml") val stomaMl: Int = 0,
    @ColumnInfo(name = "stoma_type") val stomaType: String = "",
    @ColumnInfo(name = "caregiver_name") val caregiverName: String,
    @ColumnInfo(name = "type") val type: String // "Urine" or "Stoma"
) {
    val totalAmount: Int get() = if (type == "Urine") urineMl else stomaMl
    val characteristic: String get() = if (type == "Urine") urineColor else stomaType
}
