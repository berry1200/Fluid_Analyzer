package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OutputLog
import com.example.data.model.ShiftSummary
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueLight
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.StomaTeal
import com.example.ui.theme.StomaTealLight
import com.example.ui.theme.UrineAmber
import com.example.ui.theme.UrineAmberLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecentLogsModule(
    recentLogs: List<OutputLog>,
    completedShiftSummaries: List<ShiftSummary> = emptyList(),
    urineSumMl: Int = 0,
    stomaSumMl: Int = 0,
    firstEntryTimestamp: Long? = null,
    durationText: String = "0m",
    onDeleteLog: (Long) -> Unit,
    onSignOffShiftClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)

    var expandedShiftId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recent_logs_module"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- SECTION 1: ACTIVE DAY RECENT ACTIVITY ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Active Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ClinicalBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACTIVE SESSION ENTRIES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = Slate500,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    Text(
                        text = "${recentLogs.size} logs recorded",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ClinicalBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Active Separate Subtotals Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate50)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = UrineAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Urine: ",
                            style = MaterialTheme.typography.labelSmall.copy(color = Slate500, fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "$urineSumMl ml",
                            style = MaterialTheme.typography.labelMedium.copy(color = CharcoalDark, fontWeight = FontWeight.Bold)
                        )
                    }

                    Box(modifier = Modifier.height(14.dp).width(1.dp).background(Slate200))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Opacity,
                            contentDescription = null,
                            tint = StomaTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Stoma: ",
                            style = MaterialTheme.typography.labelSmall.copy(color = Slate500, fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "$stomaSumMl ml",
                            style = MaterialTheme.typography.labelMedium.copy(color = CharcoalDark, fontWeight = FontWeight.Bold)
                        )
                    }

                    Box(modifier = Modifier.height(14.dp).width(1.dp).background(Slate200))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = durationText,
                            style = MaterialTheme.typography.labelMedium.copy(color = ClinicalBlue, fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Logs list or empty state
                if (recentLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate50)
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No outputs logged yet this active session.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Slate400,
                                fontSize = 13.sp
                            )
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentLogs.forEach { log ->
                            val isUrine = log.type == "Urine"
                            val avatarBg = if (isUrine) UrineAmberLight else StomaTealLight
                            val avatarTextColor = if (isUrine) UrineAmber else StomaTeal
                            val avatarLetter = if (isUrine) "U" else "S"
                            val amount = if (isUrine) log.urineMl else log.stomaMl
                            val char = if (isUrine) log.urineColor else log.stomaType

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Slate50)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("log_row_${log.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = avatarLetter,
                                            color = avatarTextColor,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "$amount ml",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = CharcoalDark,
                                                    fontSize = 14.sp
                                                )
                                            )
                                            if (char.isNotBlank()) {
                                                Text(
                                                    text = " • $char",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = Slate500,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${timeFormat.format(Date(log.timestamp))} • ${log.caregiverName}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Slate400,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onDeleteLog(log.id) },
                                    modifier = Modifier
                                        .size(30.dp)
                                        .testTag("delete_log_${log.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete entry",
                                        tint = Slate400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Button: Sign Off & Complete Day
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ClinicalBlueLight)
                        .border(1.5.dp, ClinicalBlue, RoundedCornerShape(14.dp))
                        .clickable { onSignOffShiftClick() }
                        .padding(horizontal = 16.dp)
                        .testTag("sign_off_shift_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SIGN OFF & COMPLETE DAY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = ClinicalBlue,
                                fontSize = 12.sp,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }
        }

        // --- SECTION 2: SIGNED-OFF DAYS HISTORY (FLEXIBLE SESSIONS & SEPARATE TOTALS) ---
        if (completedShiftSummaries.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SIGNED-OFF COMPLETED DAYS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Slate500,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        Text(
                            text = "${completedShiftSummaries.size} days",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate400,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        completedShiftSummaries.forEach { summary ->
                            val isExpanded = expandedShiftId == summary.shift.id
                            val startFormatted = summary.firstEntryTime?.let { timeFormat.format(Date(it)) } ?: timeFormat.format(Date(summary.shift.startTime))
                            val endFormatted = summary.lastEntryTime?.let { timeFormat.format(Date(it)) } ?: timeFormat.format(Date(summary.shift.endTime))
                            val shiftDate = summary.firstEntryTime?.let { dateFormat.format(Date(it)) } ?: dateFormat.format(Date(summary.shift.startTime))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedShiftId = if (isExpanded) null else summary.shift.id
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Slate50),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (summary.isAlert) AlertRed.copy(alpha = 0.4f) else BorderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    // Shift Header: Date + Expand Icon
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = ClinicalBlue,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = shiftDate,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = CharcoalDark,
                                                    fontSize = 13.sp
                                                )
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (summary.isAlert) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(AlertRedLight)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "ALERT",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = AlertRed,
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 9.sp
                                                        )
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }

                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                tint = Slate400,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Flexible Counted Span
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = Slate400,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Span: $startFormatted → $endFormatted (${summary.flexibleDurationText})",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Slate600,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // SEPARATE OUTPUTS FOR THIS COMPLETED DAY
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Urine Output Box
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(UrineAmberLight.copy(alpha = 0.5f))
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Urine:",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = UrineAmber,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                                Text(
                                                    text = "${summary.totalUrineMl} ml",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = CharcoalDark,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }

                                        // Stoma Output Box
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(StomaTealLight.copy(alpha = 0.5f))
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Stoma:",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = StomaTeal,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                                Text(
                                                    text = "${summary.totalStomaMl} ml",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = CharcoalDark,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }

                                        // Total Output Box
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Slate200)
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Total:",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = Slate600,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    )
                                                )
                                                Text(
                                                    text = "${summary.totalOutputMl} ml",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = CharcoalDark,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    // Signed off by footer
                                    if (!summary.shift.signedOffBy.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Signed off by: ${summary.shift.signedOffBy}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Slate400,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    // Expandable entries list
                                    AnimatedVisibility(
                                        visible = isExpanded,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(BorderSubtle)
                                            )
                                            Text(
                                                text = "Entries Logged (${summary.logs.size}):",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Slate500,
                                                    fontSize = 10.sp
                                                )
                                            )
                                            summary.logs.forEach { log ->
                                                val isU = log.type == "Urine"
                                                val char = if (isU) log.urineColor else log.stomaType
                                                val amt = if (isU) log.urineMl else log.stomaMl
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 2.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = if (isU) "🟡 Urine" else "🟢 Stoma",
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp
                                                            )
                                                        )
                                                        Text(
                                                            text = " • $amt ml (${if (char.isNotBlank()) char else log.type})",
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                color = Slate600,
                                                                fontSize = 11.sp
                                                            )
                                                        )
                                                    }
                                                    Text(
                                                        text = timeFormat.format(Date(log.timestamp)),
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            color = Slate400,
                                                            fontSize = 10.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


