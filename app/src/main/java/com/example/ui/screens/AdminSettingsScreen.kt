package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RetentionStatus
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalMedium
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalBlueLight
import com.example.ui.theme.OffWhiteBackground
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSettingsScreen(
    settings: ClientSettings,
    caregivers: List<Caregiver>,
    retentionStatus: RetentionStatus,
    onSaveSettings: (String, String, Int, String, Int) -> Unit,
    onAddCaregiver: (String, String) -> Unit,
    onDeleteCaregiver: (Long) -> Unit,
    onGeneratePdf: (Context, Boolean, (File) -> Unit) -> Unit,
    onSharePdf: (Context, File) -> Unit,
    onManualClearOldLogs: () -> Unit,
    onTestAlertSystem: (Context) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    var clientName by remember(settings) { mutableStateOf(settings.clientName) }
    var parentPhone by remember(settings) { mutableStateOf(settings.parentPhone) }
    var alertThreshold by remember(settings) { mutableStateOf(settings.alertThresholdMl.toString()) }
    var adminPin by remember(settings) { mutableStateOf(settings.adminPin) }
    var shiftStartHour by remember(settings) { mutableIntStateOf(settings.shiftStartHour) }

    var isLast30DaysMode by remember { mutableStateOf(true) }
    var showAddCaregiverDialog by remember { mutableStateOf(false) }
    var showManualClearConfirmDialog by remember { mutableStateOf(false) }
    var generatedFile by remember { mutableStateOf<File?>(null) }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
    val lastExportText = if (retentionStatus.lastExportDate != null) {
        dateFormat.format(Date(retentionStatus.lastExportDate))
    } else {
        "Never exported"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Admin Configuration",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = CharcoalDark
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val thresholdInt = alertThreshold.toIntOrNull() ?: 1000
                            onSaveSettings(clientName, parentPhone, thresholdInt, adminPin, shiftStartHour)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("save_settings_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhiteSurface)
            )
        },
        containerColor = OffWhiteBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ---------------- 1. CLIENT & ALERT CONFIGURATION ----------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ClinicalBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = ClinicalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Client & Alert Configuration",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        )
                    }
                    Text(
                        text = "Core parameters driving dashboard calculations and PDF headers.",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Client Name Field
                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Client Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("client_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Parent SMS Contact Field
                    OutlinedTextField(
                        value = parentPhone,
                        onValueChange = { parentPhone = it },
                        label = { Text("Parent SMS Contact") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_phone_input"),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Alert Threshold Numeric
                    OutlinedTextField(
                        value = alertThreshold,
                        onValueChange = { alertThreshold = it },
                        label = { Text("Alert Threshold (ml / 24h)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_threshold_input"),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        supportingText = { Text("Default: 1000 ml. Triggers alarm and parent SMS draft.") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Admin PIN Field
                    OutlinedTextField(
                        value = adminPin,
                        onValueChange = { if (it.length <= 6) adminPin = it },
                        label = { Text("Admin Passcode PIN (4 digits)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input"),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                }
            }

            // ---------------- 2. CAREGIVER ROSTER ----------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Caregiver Roster",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CharcoalDark
                                )
                            )
                            Text(
                                text = "Populates active caregiver selector and shift sign-offs.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                            )
                        }

                        Button(
                            onClick = { showAddCaregiverDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_caregiver_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Staff", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        caregivers.forEach { cg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(ClinicalBlueLight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cg.initials,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ClinicalBlue
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = cg.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = CharcoalDark
                                        )
                                    )
                                }

                                if (caregivers.size > 1) {
                                    IconButton(
                                        onClick = { onDeleteCaregiver(cg.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = CharcoalMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ---------------- 3. PDF EXPORT & DATA RETENTION / SAFETY LOCK ----------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ClinicalBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = ClinicalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "PDF Export & Data Pruning Module",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Date Range Selector Toggle: [Last 30 Days] | [All Recorded]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isLast30DaysMode) PureWhiteSurface else Color.Transparent)
                                .clickable { isLast30DaysMode = true }
                                .testTag("toggle_last_30_days"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Last 30 Days",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isLast30DaysMode) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isLast30DaysMode) ClinicalBlue else CharcoalMedium
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isLast30DaysMode) PureWhiteSurface else Color.Transparent)
                                .clickable { isLast30DaysMode = false }
                                .testTag("toggle_all_records"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "All Available History",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (!isLast30DaysMode) FontWeight.Bold else FontWeight.Normal,
                                    color = if (!isLast30DaysMode) ClinicalBlue else CharcoalMedium
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Safety Lock Status Visual Indicator
                    val isLockActive = retentionStatus.isSafetyLockActive
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isLockActive) AlertRedLight else Color(0xFFE8F5E9))
                            .border(
                                1.dp,
                                if (isLockActive) AlertRed.copy(alpha = 0.5f) else Color(0xFFA5D6A7),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(14.dp)
                            .testTag("safety_lock_status_indicator")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLockActive) Icons.Default.Warning else Icons.Default.Security,
                                contentDescription = null,
                                tint = if (isLockActive) AlertRed else Color(0xFF2E7D32),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Last PDF Export: $lastExportText",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLockActive) AlertRed else Color(0xFF1B5E20)
                                    )
                                )
                                Text(
                                    text = if (isLockActive) {
                                        "Safety Lock Active: Auto-deletion is paused to prevent data loss until a PDF is exported."
                                    } else {
                                        "Safety Lock Satisfied: 30-day medical retention protocol is synchronized."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isLockActive) AlertRed else Color(0xFF2E7D32),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Export Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onGeneratePdf(context, isLast30DaysMode) { file ->
                                    generatedFile = file
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("generate_pdf_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate & Save PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                if (generatedFile != null) {
                                    onSharePdf(context, generatedFile!!)
                                } else {
                                    onGeneratePdf(context, isLast30DaysMode) { file ->
                                        generatedFile = file
                                        onSharePdf(context, file)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_pdf_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, ClinicalBlue)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = ClinicalBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share PDF", color = ClinicalBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Manual Data Clear (Erases logs older than 30 days)
                    OutlinedButton(
                        onClick = { showManualClearConfirmDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("manual_data_clear_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Manual Data Clear (>30 Days)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }

            // ---------------- 4. SYSTEM DIAGNOSTICS ----------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ClinicalBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = ClinicalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "System Diagnostics & Protocol Override",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Shift Start Override
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Shift Rollover Time",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = CharcoalDark
                                )
                            )
                            Text(
                                text = "Standard care protocol begins at 08:00 AM daily.",
                                style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF1F5F9))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%02d", shiftStartHour)}:00 AM",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ClinicalBlue
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Test Alert System Diagnostic Button
                    Button(
                        onClick = { onTestAlertSystem(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_alert_system_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlertRed
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Alert System (Alarm & SMS)", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Triggers a simulated local medical alarm and drafts a test SMS to ensure notifications, volume, and contact numbers are working before a real threshold is hit.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CharcoalMuted,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }

    // Add Caregiver Dialog
    if (showAddCaregiverDialog) {
        var nameInput by remember { mutableStateOf("") }
        var initialsInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCaregiverDialog = false },
            title = { Text("Add Caregiver Staff", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            if (initialsInput.isBlank()) {
                                initialsInput = it.split(" ").mapNotNull { part -> part.firstOrNull()?.toString() }.take(2).joinToString("")
                            }
                        },
                        label = { Text("Full Name (e.g., Sarah J.)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = initialsInput,
                        onValueChange = { initialsInput = it.take(3) },
                        label = { Text("Initials (e.g., SJ)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onAddCaregiver(nameInput, initialsInput)
                            showAddCaregiverDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue)
                ) {
                    Text("Add to Roster")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCaregiverDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Manual Clear Confirmation Dialog
    if (showManualClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showManualClearConfirmDialog = false },
            title = { Text("Confirm Manual Data Cleanup", color = AlertRed, fontWeight = FontWeight.Bold) },
            text = {
                Text("This action will permanently erase all output log entries older than 30 days. Active and recent 30-day shift logs remain intact.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onManualClearOldLogs()
                        showManualClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("Confirm Erase", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
