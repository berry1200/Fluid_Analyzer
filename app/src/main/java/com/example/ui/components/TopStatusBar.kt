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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.data.model.Caregiver
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.SuccessGreen

@Composable
fun TopStatusBar(
    clientName: String,
    shiftWindowText: String,
    caregivers: List<Caregiver>,
    selectedCaregiver: Caregiver?,
    onCaregiverSelected: (Caregiver) -> Unit,
    onAdminClick: () -> Unit,
    onPdfReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedCaregiverDropdown by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureWhiteSurface,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhiteSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Left: Active Client Label + Patient Name
                Column(
                    modifier = Modifier.testTag("client_profile_header")
                ) {
                    Text(
                        text = "ACTIVE CLIENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ClinicalBlue,
                            letterSpacing = 1.2.sp,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = clientName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark,
                            fontSize = 19.sp
                        )
                    )
                }

                // Header Right: Actions + Active Caregiver Pill + Shift Window
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // PDF Reports Action
                    IconButton(
                        onClick = onPdfReportClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("pdf_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = "PDF Reports & Charts",
                            tint = ClinicalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Admin Settings Action
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("admin_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Settings",
                            tint = Slate500,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    // Caregiver Pill + Shift Subtitle Column
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        // Caregiver Selector Pill with Green Online Dot
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Slate50)
                                    .border(1.dp, BorderLight, RoundedCornerShape(50))
                                    .clickable { expandedCaregiverDropdown = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("caregiver_selector_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Green active status dot
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedCaregiver?.name ?: "Sarah J.",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = CharcoalDark,
                                        fontSize = 12.sp
                                    )
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    tint = Slate500,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = expandedCaregiverDropdown,
                                onDismissRequest = { expandedCaregiverDropdown = false }
                            ) {
                                caregivers.forEach { caregiver ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = caregiver.name,
                                                    fontWeight = if (caregiver.id == selectedCaregiver?.id) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (caregiver.id == selectedCaregiver?.id) ClinicalBlue else CharcoalDark
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "(${caregiver.initials})",
                                                    color = CharcoalMuted,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        },
                                        onClick = {
                                            onCaregiverSelected(caregiver)
                                            expandedCaregiverDropdown = false
                                        },
                                        modifier = Modifier.testTag("caregiver_item_${caregiver.initials}")
                                    )
                                }
                            }
                        }

                        // Shift Window Subtitle
                        Text(
                            text = shiftWindowText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Slate500,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            modifier = Modifier
                                .padding(top = 3.dp, end = 2.dp)
                                .testTag("shift_window_label")
                        )
                    }
                }
            }

            // Clean Minimalist Bottom Border Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderSubtle)
            )
        }
    }
}

