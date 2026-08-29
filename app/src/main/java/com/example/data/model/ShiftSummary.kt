package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShiftSummary(
    val shift: Shift,
    val totalUrineMl: Int,
    val totalStomaMl: Int,
    val totalOutputMl: Int,
    val logs: List<OutputLog> = emptyList()
) {
    val isAlert: Boolean get() = totalOutputMl >= 1000

    val firstEntryTime: Long?
        get() = logs.minOfOrNull { it.timestamp } ?: if (shift.startTime > 0) shift.startTime else null

    val lastEntryTime: Long?
        get() = logs.maxOfOrNull { it.timestamp } ?: if (shift.endTime > 0) shift.endTime else null

    val flexibleDurationText: String
        get() {
            val first = firstEntryTime
            val last = lastEntryTime ?: System.currentTimeMillis()
            if (first == null) return "No entries recorded"
            val durationMs = (last - first).coerceAtLeast(0L)
            val hours = durationMs / (1000 * 60 * 60)
            val minutes = (durationMs % (1000 * 60 * 60)) / (1000 * 60)
            return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
        }

    fun getFlexibleSpanFormatted(): String {
        val first = firstEntryTime
        val last = lastEntryTime
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US)
        val dateFmt = SimpleDateFormat("MMM d", Locale.US)
        if (first == null || last == null) {
            return dateFmt.format(Date(shift.startTime))
        }
        val dateStr = dateFmt.format(Date(first))
        val startStr = timeFmt.format(Date(first))
        val endStr = timeFmt.format(Date(last))
        return "$dateStr • $startStr → $endStr ($flexibleDurationText)"
    }
}
