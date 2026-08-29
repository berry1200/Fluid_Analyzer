package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClientSettings
import com.example.data.model.ShiftSummary
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.CharcoalMedium
import com.example.ui.theme.CharcoalMuted
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.OffWhiteBackground
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.StomaTeal
import com.example.ui.theme.UrineAmber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReportScreen(
    settings: ClientSettings,
    shiftSummaries: List<ShiftSummary>,
    onGeneratePdf: (Context, Boolean, (File) -> Unit) -> Unit,
    onSharePdf: (Context, File) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var generatedFile by remember { mutableStateOf<File?>(null) }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    val timeFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
    val shiftDateFormat = SimpleDateFormat("MMM dd", Locale.US)

    val now = System.currentTimeMillis()
    val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000L)
    val reportPeriodStr = "${dateFormat.format(Date(thirtyDaysAgo))} – ${dateFormat.format(Date(now))}"
    val generatedOnStr = timeFormat.format(Date(now))

    val totalShifts = shiftSummaries.size
    val totalCombinedOutput = shiftSummaries.sumOf { it.totalOutputMl }
    val avgDailyOutput = if (totalShifts > 0) totalCombinedOutput / totalShifts else 0
    val highestShift = shiftSummaries.maxByOrNull { it.totalOutputMl }
    val highestShiftStr = if (highestShift != null) {
        "${shiftDateFormat.format(Date(highestShift.shift.startTime))} (${highestShift.totalOutputMl} ml)"
    } else "N/A"
    val totalAlerts = shiftSummaries.count { it.isAlert }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Medical Output Report & Trends",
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
                        modifier = Modifier.testTag("report_back_button")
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
                            onGeneratePdf(context, true) { file ->
                                generatedFile = file
                                onSharePdf(context, file)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("share_pdf_header_button")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export / Share", fontWeight = FontWeight.Bold)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---------------- DOCUMENT HEADER CARD (PAGE 1) ----------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(ClinicalBlue)
                    )

                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "PATIENT FLUID OUTPUT MONITORING REPORT",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ClinicalBlue,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "Generated from 24-hour shift logs & medical threshold directives",
                            style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted),
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Fields Grid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Client Name", style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted))
                                Text(settings.clientName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = CharcoalDark))
                            }
                            Column {
                                Text("Report Period", style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted))
                                Text(reportPeriodStr, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = CharcoalDark))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Generated On", style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted))
                                Text(generatedOnStr, style = MaterialTheme.typography.bodySmall.copy(color = CharcoalDark))
                            }

                            // Threshold Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AlertRedLight)
                                    .border(1.dp, AlertRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Alert Trigger: >${settings.alertThresholdMl}ml per 24h Shift",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = AlertRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ---------------- EXECUTIVE SUMMARY (PAGE 1) ----------------
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Executive Summary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CharcoalDark
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Metric 1: Total Shifts
                    SummaryMetricCard(
                        title = "Total Shifts",
                        value = "$totalShifts",
                        modifier = Modifier.weight(1f)
                    )
                    // Metric 2: Average Daily Output
                    SummaryMetricCard(
                        title = "Avg Daily Output",
                        value = "$avgDailyOutput ml",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Metric 3: Highest Output Shift
                    SummaryMetricCard(
                        title = "Highest Shift",
                        value = highestShiftStr,
                        modifier = Modifier.weight(1.3f)
                    )
                    // Metric 4: Total Alerts
                    SummaryMetricCard(
                        title = "Alerts Triggered",
                        value = "$totalAlerts",
                        isAlert = totalAlerts > 0,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ---------------- VISUAL TREND CHART (PAGE 1) ----------------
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
                        Text(
                            text = "Visual Trend Chart (Stacked 24h Output)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CharcoalDark
                            )
                        )

                        // Legend
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(UrineAmber))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Urine", style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StomaTeal))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stoma", style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stacked Bar Chart in Jetpack Compose Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFAFAFA))
                            .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                            .padding(8.dp)
                    ) {
                        ComposeStackedBarChart(
                            shiftSummaries = shiftSummaries,
                            thresholdMl = settings.alertThresholdMl
                        )
                    }
                }
            }

            // ---------------- SHIFT-BY-SHIFT DETAILED LOG (PAGE 2) ----------------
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
                    Text(
                        text = "Shift-by-Shift Detailed Data Log",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CharcoalDark
                        )
                    )
                    Text(
                        text = "Complete unaltered chronological records for medical audit",
                        style = MaterialTheme.typography.bodySmall.copy(color = CharcoalMuted)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (shiftSummaries.isEmpty()) {
                        Text(
                            text = "No recorded shifts available in this date range.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = CharcoalMuted),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val rowDateFormat = SimpleDateFormat("MMM dd", Locale.US)
                            shiftSummaries.forEach { item ->
                                val dateStr = "${rowDateFormat.format(Date(item.shift.startTime))} (08:00 - 08:00)"
                                val urineColors = item.logs.filter { it.type == "Urine" && it.urineColor.isNotBlank() }
                                    .map { it.urineColor }.distinct().joinToString(", ")
                                val stomaTypes = item.logs.filter { it.type == "Stoma" && it.stomaType.isNotBlank() }
                                    .map { it.stomaType }.distinct().joinToString(", ")

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (item.isAlert) AlertRedLight else Color(0xFFF8FAFC))
                                        .border(
                                            1.dp,
                                            if (item.isAlert) AlertRed.copy(alpha = 0.3f) else BorderLight,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = dateStr,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (item.isAlert) AlertRed else CharcoalDark
                                                )
                                            )
                                            if (item.isAlert) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(AlertRed)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "ALERT YES",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Urine: ${item.totalUrineMl} ml ${if (urineColors.isNotBlank()) "($urineColors)" else ""}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = UrineAmber, fontWeight = FontWeight.Medium)
                                        )
                                        Text(
                                            text = "Stoma: ${item.totalStomaMl} ml ${if (stomaTypes.isNotBlank()) "($stomaTypes)" else ""}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = StomaTeal, fontWeight = FontWeight.Medium)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${item.totalOutputMl} ml",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.isAlert) AlertRed else CharcoalDark
                                            )
                                        )
                                        Text(
                                            text = item.shift.signedOffBy ?: "Active",
                                            style = MaterialTheme.typography.labelSmall.copy(color = CharcoalMuted)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onGeneratePdf(context, true) { file ->
                            generatedFile = file
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("generate_save_pdf_bottom_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ClinicalBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate & Save PDF", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (generatedFile != null) {
                            onSharePdf(context, generatedFile!!)
                        } else {
                            onGeneratePdf(context, true) { file ->
                                generatedFile = file
                                onSharePdf(context, file)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_pdf_bottom_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ClinicalBlue)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = ClinicalBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share PDF Sheet", color = ClinicalBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SummaryMetricCard(
    title: String,
    value: String,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAlert) AlertRedLight else PureWhiteSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isAlert) AlertRed.copy(alpha = 0.3f) else BorderLight
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Slate500,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isAlert) AlertRed else CharcoalDark
                )
            )
        }
    }
}

@Composable
fun ComposeStackedBarChart(
    shiftSummaries: List<ShiftSummary>,
    thresholdMl: Int
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val paddingBottom = 24.dp.toPx()
        val paddingTop = 12.dp.toPx()
        val paddingLeft = 32.dp.toPx()
        val paddingRight = 12.dp.toPx()

        val plotWidth = width - paddingLeft - paddingRight
        val plotHeight = height - paddingTop - paddingBottom
        val maxVolume = 2000f

        // Draw horizontal grid lines (0, 500, 1000, 1500, 2000)
        val steps = listOf(0, 500, 1000, 1500, 2000)
        steps.forEach { step ->
            val y = (height - paddingBottom) - (step / maxVolume * plotHeight)
            drawLine(
                color = BorderLight,
                start = Offset(paddingLeft, y),
                end = Offset(width - paddingRight, y),
                strokeWidth = 1f
            )
        }

        // Draw Red Threshold Line at thresholdMl (1000ml)
        val thresholdY = (height - paddingBottom) - (thresholdMl / maxVolume * plotHeight)
        drawLine(
            color = AlertRed,
            start = Offset(paddingLeft, thresholdY),
            end = Offset(width - paddingRight, thresholdY),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
        )

        if (shiftSummaries.isEmpty()) return@Canvas

        val barCount = shiftSummaries.size
        val slotWidth = plotWidth / barCount
        val barWidth = (slotWidth * 0.6f).coerceIn(6.dp.toPx(), 24.dp.toPx())

        shiftSummaries.forEachIndexed { i, item ->
            val centerX = paddingLeft + (i + 0.5f) * slotWidth
            val barLeft = centerX - (barWidth / 2f)

            val urineH = (item.totalUrineMl / maxVolume * plotHeight).coerceAtLeast(0f)
            val stomaH = (item.totalStomaMl / maxVolume * plotHeight).coerceAtLeast(0f)

            val urineTop = (height - paddingBottom) - urineH
            val stomaTop = urineTop - stomaH

            // Draw Urine (Amber)
            if (urineH > 0) {
                drawRect(
                    color = UrineAmber,
                    topLeft = Offset(barLeft, urineTop),
                    size = Size(barWidth, urineH)
                )
            }

            // Draw Stoma (Teal)
            if (stomaH > 0) {
                drawRect(
                    color = StomaTeal,
                    topLeft = Offset(barLeft, stomaTop),
                    size = Size(barWidth, stomaH)
                )
            }

            // Outline if Alert
            if (item.isAlert) {
                drawRect(
                    color = AlertRed,
                    topLeft = Offset(barLeft, stomaTop),
                    size = Size(barWidth, urineH + stomaH),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
