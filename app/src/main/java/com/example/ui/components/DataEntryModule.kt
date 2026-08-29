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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.ClinicalBlueBorder
import com.example.ui.theme.ClinicalBlueLight
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.StomaTeal
import com.example.ui.theme.UrineAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataEntryModule(
    selectedType: String,
    volumeInput: String,
    selectedCharacteristic: String,
    customTimestamp: Long?,
    isNumpadVisible: Boolean,
    onTypeSelected: (String) -> Unit,
    onCharacteristicSelected: (String) -> Unit,
    onToggleNumpad: () -> Unit,
    onNumpadDigit: (String) -> Unit,
    onNumpadBackspace: () -> Unit,
    onNumpadClear: () -> Unit,
    onNumpadPreset: (Int) -> Unit,
    onEditTimestampClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormat = SimpleDateFormat("h:mm a (MMM d)", Locale.US)
    val displayTimeStr = if (customTimestamp != null) {
        timeFormat.format(Date(customTimestamp))
    } else {
        timeFormat.format(Date())
    }

    val isBackdated = customTimestamp != null

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("data_entry_module"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Timestamp Header & Backdate Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Timestamp",
                        tint = if (isBackdated) ClinicalBlue else Slate400,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBackdated) "Backdated: $displayTimeStr" else "Entry Time: $displayTimeStr",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isBackdated) ClinicalBlue else Slate600,
                            fontWeight = if (isBackdated) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    )
                }

                IconButton(
                    onClick = onEditTimestampClick,
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("edit_timestamp_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Time",
                        tint = ClinicalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Output Selector: Segmented Toggle [ Urine ] | [ Stoma ]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate100)
                    .padding(3.dp)
                    .testTag("output_type_toggle")
            ) {
                // Urine Tab
                val isUrine = selectedType == "Urine"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (isUrine) PureWhiteSurface else Color.Transparent)
                        .border(
                            if (isUrine) 1.dp else 0.dp,
                            if (isUrine) BorderLight else Color.Transparent,
                            RoundedCornerShape(13.dp)
                        )
                        .clickable { onTypeSelected("Urine") }
                        .testTag("toggle_urine"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(UrineAmber)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Urine",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isUrine) ClinicalBlue else Slate500,
                                fontSize = 14.sp
                            )
                        )
                    }
                }

                // Stoma Tab
                val isStoma = selectedType == "Stoma"
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (isStoma) PureWhiteSurface else Color.Transparent)
                        .border(
                            if (isStoma) 1.dp else 0.dp,
                            if (isStoma) BorderLight else Color.Transparent,
                            RoundedCornerShape(13.dp)
                        )
                        .clickable { onTypeSelected("Stoma") }
                        .testTag("toggle_stoma"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(StomaTeal)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Stoma",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isStoma) ClinicalBlue else Slate500,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Characteristics (Dynamic Chips)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CHARACTERISTICS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Slate400,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                val chips = if (selectedType == "Urine") {
                    listOf("Clear", "Pale Yellow", "Dark", "Blood-tinged")
                } else {
                    listOf("Liquid", "Loose", "Formed")
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chips.forEach { chipName ->
                        val isSelected = selectedCharacteristic == chipName
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) ClinicalBlueLight else Slate50)
                                .border(
                                    1.dp,
                                    if (isSelected) ClinicalBlueBorder else Slate200,
                                    RoundedCornerShape(50)
                                )
                                .clickable { onCharacteristicSelected(chipName) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("chip_$chipName"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chipName,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) ClinicalBlue else Slate600,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Input Volume Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate50)
                    .border(
                        1.5.dp,
                        if (isNumpadVisible) ClinicalBlue else BorderSubtle,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
                    .testTag("volume_input_field")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onToggleNumpad() }
                    ) {
                        Text(
                            text = "INPUT VOLUME",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate400,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (volumeInput.isBlank()) "0" else volumeInput,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (volumeInput.isBlank()) Slate400 else CharcoalDark,
                                    fontSize = 24.sp
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ml",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Slate400,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }

                    // Stepper / Quick Action Buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stepper -50
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhiteSurface)
                                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                                .clickable {
                                    val currentVal = volumeInput.toIntOrNull() ?: 0
                                    val newVal = (currentVal - 50).coerceAtLeast(0)
                                    onNumpadClear()
                                    if (newVal > 0) onNumpadDigit(newVal.toString())
                                }
                                .testTag("stepper_minus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease",
                                tint = CharcoalDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Stepper +50
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhiteSurface)
                                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                                .clickable {
                                    val currentVal = volumeInput.toIntOrNull() ?: 0
                                    val newVal = currentVal + 50
                                    onNumpadClear()
                                    onNumpadDigit(newVal.toString())
                                }
                                .testTag("stepper_plus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase",
                                tint = CharcoalDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Keypad trigger
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isNumpadVisible) ClinicalBlueLight else PureWhiteSurface)
                                .border(
                                    1.dp,
                                    if (isNumpadVisible) ClinicalBlue else Slate200,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onToggleNumpad() }
                                .testTag("keypad_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isNumpadVisible) Icons.Default.KeyboardHide else Icons.Default.Keyboard,
                                contentDescription = "Keypad",
                                tint = if (isNumpadVisible) ClinicalBlue else Slate600,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // In-app Numpad Drawer
            AnimatedVisibility(
                visible = isNumpadVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    CustomNumpad(
                        onDigitClick = onNumpadDigit,
                        onBackspaceClick = onNumpadBackspace,
                        onClearClick = onNumpadClear,
                        onPresetAddClick = onNumpadPreset
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Button: Full-width Blue Button: "SAVE ENTRY"
            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_entry_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ClinicalBlue,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = "SAVE ENTRY",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.2.sp
                    )
                )
            }
        }
    }
}

