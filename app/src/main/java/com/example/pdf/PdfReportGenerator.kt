package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.ClientSettings
import com.example.data.model.ShiftSummary
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // Standard A4 portrait width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // Standard A4 portrait height in points

    fun generateReport(
        context: Context,
        settings: ClientSettings,
        shiftSummaries: List<ShiftSummary>,
        startDate: Long,
        endDate: Long
    ): File {
        val document = PdfDocument()

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val timeFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
        val shiftDateFormat = SimpleDateFormat("MMM dd", Locale.US)

        val reportPeriodStr = "${dateFormat.format(Date(startDate))} – ${dateFormat.format(Date(endDate))}"
        val generatedOnStr = timeFormat.format(Date())

        // Compute Executive Summary statistics
        val totalShifts = shiftSummaries.size
        val totalCombinedOutput = shiftSummaries.sumOf { it.totalOutputMl }
        val avgDailyOutput = if (totalShifts > 0) totalCombinedOutput / totalShifts else 0
        val highestShift = shiftSummaries.maxByOrNull { it.totalOutputMl }
        val highestShiftStr = if (highestShift != null) {
            "${shiftDateFormat.format(Date(highestShift.shift.startTime))} (${highestShift.totalOutputMl} ml)"
        } else {
            "N/A"
        }
        val totalAlerts = shiftSummaries.count { it.isAlert }

        // ---------------- PAGE 1: Header, Executive Summary & Visual Trend Chart ----------------
        val pageInfo1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page1 = document.startPage(pageInfo1)
        val canvas1 = page1.canvas

        drawPage1(
            canvas = canvas1,
            clientName = settings.clientName,
            reportPeriod = reportPeriodStr,
            generatedOn = generatedOnStr,
            thresholdMl = settings.alertThresholdMl,
            totalShifts = totalShifts,
            avgDailyOutput = avgDailyOutput,
            highestShiftStr = highestShiftStr,
            totalAlerts = totalAlerts,
            shiftSummaries = shiftSummaries
        )
        document.finishPage(page1)

        // ---------------- PAGE 2+: Shift-by-Shift Detailed Log ----------------
        val itemsPerPage = 12
        val chunks = if (shiftSummaries.isEmpty()) listOf(emptyList()) else shiftSummaries.chunked(itemsPerPage)

        chunks.forEachIndexed { index, chunk ->
            val pageNumber = index + 2
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            drawShiftLogsPage(
                canvas = canvas,
                clientName = settings.clientName,
                reportPeriod = reportPeriodStr,
                pageNumber = pageNumber,
                totalPages = chunks.size + 1,
                shiftSummariesChunk = chunk
            )
            document.finishPage(page)
        }

        // Save PDF to app reports folder
        val reportsDir = File(context.filesDir, "reports").apply { mkdirs() }
        val fileName = "Fluid_Report_${settings.clientName.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val outputFile = File(reportsDir, fileName)

        FileOutputStream(outputFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()

        return outputFile
    }

    private fun drawPage1(
        canvas: Canvas,
        clientName: String,
        reportPeriod: String,
        generatedOn: String,
        thresholdMl: Int,
        totalShifts: Int,
        avgDailyOutput: Int,
        highestShiftStr: String,
        totalAlerts: Int,
        shiftSummaries: List<ShiftSummary>
    ) {
        val margin = 36f

        // Background
        val bgPaint = Paint().apply { color = Color.parseColor("#F8F9FA") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // Paints
        val primaryBlue = Color.parseColor("#0056B3")
        val alertRed = Color.parseColor("#DC3545")
        val darkCharcoal = Color.parseColor("#212529")
        val mutedCharcoal = Color.parseColor("#6C757D")
        val cardBorder = Color.parseColor("#E2E8F0")

        val titlePaint = Paint().apply {
            color = primaryBlue
            textSize = 18f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val subtitlePaint = Paint().apply {
            color = mutedCharcoal
            textSize = 10f
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = darkCharcoal
            textSize = 10.5f
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = darkCharcoal
            textSize = 11f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // --- Document Header Card ---
        var currentY = 32f
        val headerCard = RectF(margin, currentY, PAGE_WIDTH - margin, currentY + 110f)
        val cardPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val cardStrokePaint = Paint().apply {
            color = cardBorder
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        canvas.drawRoundRect(headerCard, 8f, 8f, cardPaint)
        canvas.drawRoundRect(headerCard, 8f, 8f, cardStrokePaint)

        // Header Top Bar Accent
        val accentPaint = Paint().apply { color = primaryBlue; style = Paint.Style.FILL }
        canvas.drawRoundRect(RectF(margin, currentY, PAGE_WIDTH - margin, currentY + 5f), 4f, 4f, accentPaint)

        // Header Text
        canvas.drawText("PATIENT FLUID OUTPUT MONITORING REPORT", margin + 14f, currentY + 24f, titlePaint)
        canvas.drawText("Confidential Medical Log & Shift Tracking Protocol", margin + 14f, currentY + 38f, subtitlePaint)

        // Fields Grid in Header
        val col1X = margin + 14f
        val col2X = margin + 260f
        val row1Y = currentY + 60f
        val row2Y = currentY + 84f

        canvas.drawText("Client Name:", col1X, row1Y, subtitlePaint)
        canvas.drawText(clientName, col1X + 65f, row1Y, boldTextPaint)

        canvas.drawText("Report Period:", col2X, row1Y, subtitlePaint)
        canvas.drawText(reportPeriod, col2X + 75f, row1Y, boldTextPaint)

        canvas.drawText("Generated On:", col1X, row2Y, subtitlePaint)
        canvas.drawText(generatedOn, col1X + 75f, row2Y, textPaint)

        // Threshold Badge
        val ruleText = "Alert Trigger: >${thresholdMl}ml per 24h Shift"
        val badgeBg = RectF(col2X, row2Y - 14f, col2X + 220f, row2Y + 8f)
        val badgePaint = Paint().apply { color = Color.parseColor("#FEE2E2"); style = Paint.Style.FILL }
        val badgeTextPaint = Paint().apply {
            color = alertRed
            textSize = 9.5f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawRoundRect(badgeBg, 4f, 4f, badgePaint)
        canvas.drawText(ruleText, col2X + 8f, row2Y - 2f, badgeTextPaint)

        currentY += 124f

        // --- Executive Summary Section ---
        val execTitlePaint = Paint().apply {
            color = darkCharcoal
            textSize = 13f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Executive Summary", margin, currentY + 12f, execTitlePaint)
        currentY += 20f

        // 4 Summary Metric Cards
        val availableWidth = PAGE_WIDTH - (margin * 2)
        val cardSpacing = 8f
        val metricCardWidth = (availableWidth - (cardSpacing * 3)) / 4f
        val metricCardHeight = 62f

        val metrics = listOf(
            Pair("Total Shifts Tracked", "$totalShifts"),
            Pair("Average Daily Output", "$avgDailyOutput ml"),
            Pair("Highest Output Shift", highestShiftStr),
            Pair("Total Alerts Triggered", "$totalAlerts")
        )

        metrics.forEachIndexed { i, metric ->
            val cardLeft = margin + i * (metricCardWidth + cardSpacing)
            val cardRect = RectF(cardLeft, currentY, cardLeft + metricCardWidth, currentY + metricCardHeight)

            val mBgPaint = Paint().apply {
                color = if (i == 3 && totalAlerts > 0) Color.parseColor("#FEF2F2") else Color.WHITE
                style = Paint.Style.FILL
            }
            val mBorderPaint = Paint().apply {
                color = if (i == 3 && totalAlerts > 0) Color.parseColor("#F87171") else cardBorder
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(cardRect, 6f, 6f, mBgPaint)
            canvas.drawRoundRect(cardRect, 6f, 6f, mBorderPaint)

            val mLabelPaint = Paint().apply {
                color = mutedCharcoal
                textSize = 8f
                isAntiAlias = true
            }
            val mValPaint = Paint().apply {
                color = if (i == 3 && totalAlerts > 0) alertRed else darkCharcoal
                textSize = if (i == 2 && metric.second.length > 10) 9.5f else 12f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            canvas.drawText(metric.first, cardLeft + 8f, currentY + 18f, mLabelPaint)
            canvas.drawText(metric.second, cardLeft + 8f, currentY + 42f, mValPaint)
        }

        currentY += metricCardHeight + 24f

        // --- Visual Trend Chart Section ---
        canvas.drawText("Visual Trend Chart (Stacked 24h Output: Urine & Stoma)", margin, currentY + 12f, execTitlePaint)

        // Legend
        val legendY = currentY + 12f
        val legUrinePaint = Paint().apply { color = Color.parseColor("#F59E0B"); style = Paint.Style.FILL }
        val legStomaPaint = Paint().apply { color = Color.parseColor("#10B981"); style = Paint.Style.FILL }
        val legAlertPaint = Paint().apply { color = alertRed; strokeWidth = 2f; style = Paint.Style.STROKE }

        canvas.drawRect(PAGE_WIDTH - margin - 220f, legendY - 8f, PAGE_WIDTH - margin - 208f, legendY + 2f, legUrinePaint)
        canvas.drawText("Urine", PAGE_WIDTH - margin - 204f, legendY, subtitlePaint)

        canvas.drawRect(PAGE_WIDTH - margin - 160f, legendY - 8f, PAGE_WIDTH - margin - 148f, legendY + 2f, legStomaPaint)
        canvas.drawText("Stoma", PAGE_WIDTH - margin - 144f, legendY, subtitlePaint)

        canvas.drawLine(PAGE_WIDTH - margin - 95f, legendY - 3f, PAGE_WIDTH - margin - 75f, legendY - 3f, legAlertPaint)
        canvas.drawText("Threshold (1000ml)", PAGE_WIDTH - margin - 70f, legendY, subtitlePaint)

        currentY += 24f

        // Chart Container Box
        val chartBoxHeight = 350f
        val chartBox = RectF(margin, currentY, PAGE_WIDTH - margin, currentY + chartBoxHeight)
        canvas.drawRoundRect(chartBox, 8f, 8f, cardPaint)
        canvas.drawRoundRect(chartBox, 8f, 8f, cardStrokePaint)

        // Draw Stacked Bar Chart inside Box
        drawStackedBarChart(
            canvas = canvas,
            box = chartBox,
            shiftSummaries = shiftSummaries,
            thresholdMl = thresholdMl
        )

        // Footer Note on Page 1
        val footerPaint = Paint().apply {
            color = mutedCharcoal
            textSize = 8.5f
            isAntiAlias = true
        }
        canvas.drawText(
            "Page 1 of ${if (shiftSummaries.isEmpty()) 2 else ((shiftSummaries.size - 1) / 12 + 2)} • Shift-by-Shift Detailed Data Grid begins on Page 2",
            margin,
            PAGE_HEIGHT - 20f,
            footerPaint
        )
    }

    private fun drawStackedBarChart(
        canvas: Canvas,
        box: RectF,
        shiftSummaries: List<ShiftSummary>,
        thresholdMl: Int
    ) {
        val chartPaddingLeft = 45f
        val chartPaddingRight = 20f
        val chartPaddingTop = 30f
        val chartPaddingBottom = 40f

        val plotLeft = box.left + chartPaddingLeft
        val plotRight = box.right - chartPaddingRight
        val plotTop = box.top + chartPaddingTop
        val plotBottom = box.bottom - chartPaddingBottom

        val plotWidth = plotRight - plotLeft
        val plotHeight = plotBottom - plotTop

        val maxVolume = 2000f // Scale up to 2000 ml
        val gridLinePaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1f
        }
        val axisLabelPaint = Paint().apply {
            color = Color.parseColor("#6C757D")
            textSize = 8.5f
            isAntiAlias = true
        }

        // Draw Y-Axis Horizontal Grid Lines and Labels (0, 500, 1000, 1500, 2000 ml)
        val gridSteps = listOf(0, 500, 1000, 1500, 2000)
        gridSteps.forEach { stepVal ->
            val yPos = plotBottom - (stepVal / maxVolume * plotHeight)
            canvas.drawLine(plotLeft, yPos, plotRight, yPos, gridLinePaint)
            canvas.drawText("${stepVal}ml", box.left + 8f, yPos + 3f, axisLabelPaint)
        }

        // Draw Threshold Line (1000 ml) - Hard bold red line
        val thresholdY = plotBottom - (thresholdMl / maxVolume * plotHeight)
        val thresholdPaint = Paint().apply {
            color = Color.parseColor("#DC3545")
            strokeWidth = 2.5f
            pathEffect = DashPathEffect(floatArrayOf(8f, 4f), 0f)
            isAntiAlias = true
        }
        canvas.drawLine(plotLeft, thresholdY, plotRight, thresholdY, thresholdPaint)

        val thresholdLabelPaint = Paint().apply {
            color = Color.parseColor("#DC3545")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("ALERT THRESHOLD (${thresholdMl}ml)", plotRight - 150f, thresholdY - 5f, thresholdLabelPaint)

        // Draw Stacked Bars
        if (shiftSummaries.isEmpty()) {
            val emptyPaint = Paint().apply {
                color = Color.parseColor("#6C757D")
                textSize = 12f
                isAntiAlias = true
            }
            canvas.drawText("No shift records in selected date range", plotLeft + 80f, plotTop + 100f, emptyPaint)
            return
        }

        val shiftDateFormat = SimpleDateFormat("d MMM", Locale.US)
        val numBars = shiftSummaries.size
        val maxBars = 30
        val totalSlotWidth = plotWidth / numBars.coerceAtLeast(1)
        val barWidth = (totalSlotWidth * 0.65f).coerceIn(8f, 32f)

        val urinePaint = Paint().apply { color = Color.parseColor("#F59E0B"); style = Paint.Style.FILL }
        val stomaPaint = Paint().apply { color = Color.parseColor("#10B981"); style = Paint.Style.FILL }
        val alertOutlinePaint = Paint().apply {
            color = Color.parseColor("#DC3545")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val barValTextPaint = Paint().apply {
            color = Color.parseColor("#212529")
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        shiftSummaries.forEachIndexed { i, item ->
            val centerX = plotLeft + (i + 0.5f) * totalSlotWidth
            val barLeft = centerX - barWidth / 2f
            val barRight = centerX + barWidth / 2f

            val urineHeight = (item.totalUrineMl / maxVolume * plotHeight).coerceAtLeast(0f)
            val stomaHeight = (item.totalStomaMl / maxVolume * plotHeight).coerceAtLeast(0f)

            val urineTop = plotBottom - urineHeight
            val stomaTop = urineTop - stomaHeight

            // Draw Urine (Bottom bar)
            if (urineHeight > 0) {
                canvas.drawRect(barLeft, urineTop, barRight, plotBottom, urinePaint)
            }

            // Draw Stoma (Top bar)
            if (stomaHeight > 0) {
                canvas.drawRect(barLeft, stomaTop, barRight, urineTop, stomaPaint)
            }

            // Highlight border if alert day
            if (item.isAlert) {
                canvas.drawRect(barLeft, stomaTop, barRight, plotBottom, alertOutlinePaint)
            }

            // Total volume text on top of bar
            if (item.totalOutputMl > 0) {
                val totalStr = "${item.totalOutputMl}"
                val textW = barValTextPaint.measureText(totalStr)
                canvas.drawText(totalStr, centerX - (textW / 2f), stomaTop - 4f, barValTextPaint)
            }

            // X-Axis Label (Shift Date)
            val dateLabel = shiftDateFormat.format(Date(item.shift.startTime))
            val dateTextW = axisLabelPaint.measureText(dateLabel)
            canvas.drawText(dateLabel, centerX - (dateTextW / 2f), plotBottom + 14f, axisLabelPaint)
        }
    }

    private fun drawShiftLogsPage(
        canvas: Canvas,
        clientName: String,
        reportPeriod: String,
        pageNumber: Int,
        totalPages: Int,
        shiftSummariesChunk: List<ShiftSummary>
    ) {
        val margin = 36f

        // Background
        val bgPaint = Paint().apply { color = Color.parseColor("#F8F9FA") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        val primaryBlue = Color.parseColor("#0056B3")
        val darkCharcoal = Color.parseColor("#212529")
        val mutedCharcoal = Color.parseColor("#6C757D")
        val alertRed = Color.parseColor("#DC3545")
        val cardBorder = Color.parseColor("#E2E8F0")

        var currentY = 32f

        // Page Header
        val titlePaint = Paint().apply {
            color = primaryBlue
            textSize = 14f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = mutedCharcoal
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText("SHIFT-BY-SHIFT DETAILED LOG", margin, currentY + 10f, titlePaint)
        canvas.drawText("Client: $clientName  •  Period: $reportPeriod", margin, currentY + 24f, subPaint)

        currentY += 38f

        // Table Header
        val tableWidth = PAGE_WIDTH - (margin * 2)
        val colWidths = floatArrayOf(
            110f, // Shift Date & Window
            75f,  // Total Output (ml)
            135f, // Urine (ml) & Color
            110f, // Stoma (ml) & Type
            45f,  // Alert?
            48f   // Caregiver Sign-Off
        )

        val headerHeight = 26f
        val headerRect = RectF(margin, currentY, margin + tableWidth, currentY + headerHeight)
        val headerBgPaint = Paint().apply { color = Color.parseColor("#0056B3"); style = Paint.Style.FILL }
        canvas.drawRoundRect(headerRect, 4f, 4f, headerBgPaint)

        val colHeaderTitles = listOf("Shift Date", "Total Output", "Urine (ml) & Color", "Stoma (ml) & Type", "Alert?", "Sign-Off")
        val thTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 8.5f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var colX = margin
        colHeaderTitles.forEachIndexed { i, title ->
            canvas.drawText(title, colX + 6f, currentY + 16f, thTextPaint)
            colX += colWidths[i]
        }

        currentY += headerHeight

        val rowHeight = 44f
        val shiftFormat = SimpleDateFormat("MMM dd (HH:mm", Locale.US)
        val endFormat = SimpleDateFormat("HH:mm)", Locale.US)

        val rowBgEven = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val rowBgOdd = Paint().apply { color = Color.parseColor("#F1F5F9"); style = Paint.Style.FILL }
        val rowAlertBg = Paint().apply { color = Color.parseColor("#FEF2F2"); style = Paint.Style.FILL }
        val borderPaint = Paint().apply { color = cardBorder; strokeWidth = 0.5f }

        val tdTextPaint = Paint().apply {
            color = darkCharcoal
            textSize = 8.5f
            isAntiAlias = true
        }
        val tdSmallPaint = Paint().apply {
            color = mutedCharcoal
            textSize = 7.5f
            isAntiAlias = true
        }
        val tdAlertPaint = Paint().apply {
            color = alertRed
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        shiftSummariesChunk.forEachIndexed { rowIndex, item ->
            val rowY = currentY + (rowIndex * rowHeight)
            val rowRect = RectF(margin, rowY, margin + tableWidth, rowY + rowHeight)

            val bg = when {
                item.isAlert -> rowAlertBg
                rowIndex % 2 == 0 -> rowBgEven
                else -> rowBgOdd
            }
            canvas.drawRect(rowRect, bg)
            canvas.drawLine(margin, rowY + rowHeight, margin + tableWidth, rowY + rowHeight, borderPaint)

            // Shift Date & Window
            val dateStr = "${shiftFormat.format(Date(item.shift.startTime))} - ${endFormat.format(Date(item.shift.endTime))}"
            canvas.drawText(dateStr, margin + 6f, rowY + 18f, if (item.isAlert) tdAlertPaint else tdTextPaint)

            // Total Output
            val totalStr = "${item.totalOutputMl} ml"
            canvas.drawText(totalStr, margin + colWidths[0] + 6f, rowY + 18f, if (item.isAlert) tdAlertPaint else tdTextPaint)

            // Urine Details (combine colors/notes)
            val urineColors = item.logs.filter { it.type == "Urine" && it.urineColor.isNotBlank() }
                .map { it.urineColor }
                .distinct()
                .joinToString(", ")
            val urineStr = "${item.totalUrineMl} ml"
            val urineDetailStr = if (urineColors.isNotBlank()) "($urineColors)" else ""
            val urineColX = margin + colWidths[0] + colWidths[1]
            canvas.drawText(urineStr, urineColX + 6f, rowY + 16f, tdTextPaint)
            if (urineDetailStr.isNotBlank()) {
                canvas.drawText(urineDetailStr, urineColX + 6f, rowY + 28f, tdSmallPaint)
            }

            // Stoma Details
            val stomaTypes = item.logs.filter { it.type == "Stoma" && it.stomaType.isNotBlank() }
                .map { it.stomaType }
                .distinct()
                .joinToString(", ")
            val stomaStr = "${item.totalStomaMl} ml"
            val stomaDetailStr = if (stomaTypes.isNotBlank()) "($stomaTypes)" else ""
            val stomaColX = urineColX + colWidths[2]
            canvas.drawText(stomaStr, stomaColX + 6f, rowY + 16f, tdTextPaint)
            if (stomaDetailStr.isNotBlank()) {
                canvas.drawText(stomaDetailStr, stomaColX + 6f, rowY + 28f, tdSmallPaint)
            }

            // Alert?
            val alertColX = stomaColX + colWidths[3]
            val alertStr = if (item.isAlert) "YES" else "No"
            canvas.drawText(alertStr, alertColX + 6f, rowY + 18f, if (item.isAlert) tdAlertPaint else tdTextPaint)

            // Caregiver Sign-off
            val signOffColX = alertColX + colWidths[4]
            val signOffStr = item.shift.signedOffBy ?: "Active"
            canvas.drawText(signOffStr, signOffColX + 6f, rowY + 18f, tdTextPaint)
        }

        // Page Footer
        val footerPaint = Paint().apply {
            color = mutedCharcoal
            textSize = 8.5f
            isAntiAlias = true
        }
        canvas.drawText("Page $pageNumber of $totalPages • Fluid Output Medical Record", margin, PAGE_HEIGHT - 20f, footerPaint)
    }

    fun getShareableUri(context: Context, pdfFile: File) = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        pdfFile
    )
}
