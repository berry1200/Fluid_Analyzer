package com.example.ui.components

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueLight
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun BackdateDialog(
    initialTimestamp: Long?,
    onTimestampSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val cal = Calendar.getInstance()
    if (initialTimestamp != null) {
        cal.timeInMillis = initialTimestamp
    }

    var selectedHour by remember { mutableIntStateOf(cal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(cal.get(Calendar.MINUTE)) }
    var minuteOffset by remember { mutableIntStateOf(0) }

    val previewCal = Calendar.getInstance().apply {
        if (initialTimestamp != null) timeInMillis = initialTimestamp
        set(Calendar.HOUR_OF_DAY, selectedHour)
        set(Calendar.MINUTE, selectedMinute)
        add(Calendar.MINUTE, minuteOffset)
    }

    val timeFormat = SimpleDateFormat("h:mm a (EEEE, MMM d)", Locale.US)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("backdate_dialog"),
        containerColor = PureWhiteSurface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ClinicalBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = ClinicalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Adjust Entry Timestamp",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark
                        )
                    )
                    Text(
                        text = "Backdate recording time",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Time Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate100)
                        .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = timeFormat.format(Date(previewCal.timeInMillis)),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ClinicalBlue,
                            fontSize = 17.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Quick Adjust Presets:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Slate500,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Pair("Now", 0),
                        Pair("-15m", -15),
                        Pair("-30m", -30),
                        Pair("-1h", -60),
                        Pair("-2h", -120)
                    ).forEach { preset ->
                        val isSelected = minuteOffset == preset.second
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ClinicalBlue else Slate100)
                                .border(
                                    1.dp,
                                    if (isSelected) ClinicalBlue else BorderLight,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (preset.second == 0) {
                                        val now = Calendar.getInstance()
                                        selectedHour = now.get(Calendar.HOUR_OF_DAY)
                                        selectedMinute = now.get(Calendar.MINUTE)
                                        minuteOffset = 0
                                    } else {
                                        minuteOffset = preset.second
                                    }
                                }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.first,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else CharcoalDark,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onTimestampSelected(previewCal.timeInMillis)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ClinicalBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_timestamp_button")
            ) {
                Text("Apply Time", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onTimestampSelected(null) }, // reset to current now
                modifier = Modifier.testTag("reset_to_now_button")
            ) {
                Text(
                    text = "Reset to Now",
                    color = Slate500,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

