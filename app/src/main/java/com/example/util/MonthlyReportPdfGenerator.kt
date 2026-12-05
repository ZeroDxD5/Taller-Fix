package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.MonthlyReportSummary
import com.example.model.RankedStatItem
import java.io.File
import java.io.FileOutputStream

object MonthlyReportPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun generateAndShareMonthlyReport(
        context: Context,
        summary: MonthlyReportSummary,
        useAllTimeRankings: Boolean = true
    ): Result<File> {
        return runCatching {
            val file = generatePdfFile(context, summary, useAllTimeRankings)
            sharePdfFile(context, file, Formatters.formatMonthYear(summary.year, summary.monthZeroBased))
            file
        }
    }

    fun generatePdfFile(
        context: Context,
        summary: MonthlyReportSummary,
        useAllTimeRankings: Boolean = true
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val monthNum = (summary.monthZeroBased + 1).toString().padStart(2, '0')
        val outputFile = File(reportsDir, "TallerFix_Reporte_${summary.year}_$monthNum.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawFirstPage(page.canvas, summary, useAllTimeRankings)
        document.finishPage(page)

        // Additional page if there are more than 10 completed orders in the month
        val remainingOrders = summary.monthCompletedOrders.drop(10)
        if (remainingOrders.isNotEmpty()) {
            remainingOrders.chunked(22).forEachIndexed { idx, chunk ->
                val extraInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, idx + 2).create()
                val extraPage = document.startPage(extraInfo)
                drawOrdersContinuationPage(
                    canvas = extraPage.canvas,
                    monthLabel = Formatters.formatMonthYear(summary.year, summary.monthZeroBased),
                    orders = chunk,
                    startIndex = 10 + (idx * 22) + 1
                )
                document.finishPage(extraPage)
            }
        }

        FileOutputStream(outputFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        return outputFile
    }

    private fun sharePdfFile(context: Context, file: File, monthLabel: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Reporte Mensual TallerFix - $monthLabel")
            putExtra(Intent.EXTRA_TEXT, "Adjunto el reporte mensual de estadísticas y caja de TallerFix ($monthLabel).")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Exportar reporte mensual PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawFirstPage(
        canvas: Canvas,
        summary: MonthlyReportSummary,
        useAllTimeRankings: Boolean
    ) {
        val contentWidth = PAGE_WIDTH - (MARGIN * 2)
        val monthLabel = Formatters.formatMonthYear(summary.year, summary.monthZeroBased)

        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })

        // Header banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, Paint().apply { color = Color.parseColor("#0F4C81") })
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("TallerFix • Reporte Mensual", MARGIN, 44f, titlePaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 11.5f
        }
        canvas.drawText(
            "Período: $monthLabel   •   Emitido: ${Formatters.formatDateTime(System.currentTimeMillis())}",
            MARGIN,
            70f,
            subPaint
        )

        var y = 116f
        y = drawSectionHeading(canvas, "RESUMEN FINANCIERO Y OPERATIVO ($monthLabel)", MARGIN, y)

        // 2x2 KPI Cards
        val gap = 12f
        val cardW = (contentWidth - gap) / 2f
        val cardH = 62f

        drawKpiBox(
            canvas = canvas,
            rect = RectF(MARGIN, y, MARGIN + cardW, y + cardH),
            label = "TOTAL FACTURADO",
            value = Formatters.formatCurrency(summary.totalBilled),
            bgHex = "#EFF6FF",
            borderHex = "#1D4ED8",
            valueHex = "#0F4C81"
        )
        drawKpiBox(
            canvas = canvas,
            rect = RectF(MARGIN + cardW + gap, y, PAGE_WIDTH - MARGIN, y + cardH),
            label = "COSTO EN REPUESTOS",
            value = Formatters.formatCurrency(summary.totalPartCost),
            bgHex = "#FEF3C7",
            borderHex = "#B45309",
            valueHex = "#78350F"
        )
        y += cardH + 10f

        drawKpiBox(
            canvas = canvas,
            rect = RectF(MARGIN, y, MARGIN + cardW, y + cardH),
            label = "GANANCIA NETA LIMPIA",
            value = Formatters.formatCurrency(summary.netRepairProfit),
            bgHex = if (summary.netRepairProfit >= 0.0) "#DCFCE7" else "#FEE2E2",
            borderHex = if (summary.netRepairProfit >= 0.0) "#15803D" else "#B91C1C",
            valueHex = if (summary.netRepairProfit >= 0.0) "#14532D" else "#7F1D1D"
        )
        drawKpiBox(
            canvas = canvas,
            rect = RectF(MARGIN + cardW + gap, y, PAGE_WIDTH - MARGIN, y + cardH),
            label = "EQUIPOS REPARADOS / ENTREGADOS",
            value = "${summary.repairedAndDeliveredCount} (${summary.deliveredCount} entregados)",
            bgHex = "#F8FAFC",
            borderHex = "#64748B",
            valueHex = "#0F172A"
        )
        y += cardH + 12f

        // Cashflow summary bar
        val cashRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 48f)
        canvas.drawRoundRect(cashRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") })
        canvas.drawRoundRect(
            cashRect,
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
        )
        val cashLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "CAJA DEL MES:  Ganancia reparaciones ${Formatters.formatCurrency(summary.netRepairProfit)}  +  Ingresos extra ${Formatters.formatCurrency(summary.extraIncome)}  -  Gastos ${Formatters.formatCurrency(summary.workshopExpenses)}",
            MARGIN + 10f,
            y + 19f,
            cashLabelPaint
        )
        val realCashPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (summary.realCashBalance >= 0.0) Color.parseColor("#15803D") else Color.parseColor("#B91C1C")
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(
            "SALDO REAL EN CAJA: ${Formatters.formatCurrency(summary.realCashBalance)}",
            MARGIN + 10f,
            y + 38f,
            realCashPaint
        )
        y += 64f

        // Rankings
        val issues = if (useAllTimeRankings) summary.allTimeTopIssues else summary.monthTopIssues
        val models = if (useAllTimeRankings) summary.allTimeTopModels else summary.monthTopModels
        val rankingScopeTag = if (useAllTimeRankings) "HISTORIAL COMPLETO" else monthLabel.uppercase()
        y = drawSectionHeading(canvas, "ESTADÍSTICAS TOP 5 ($rankingScopeTag)", MARGIN, y)

        val colW = (contentWidth - gap) / 2f
        val issuesBottom = drawRankingColumn(
            canvas = canvas,
            title = "Top 5 Fallas más frecuentes",
            items = issues,
            left = MARGIN,
            top = y,
            width = colW
        )
        val modelsBottom = drawRankingColumn(
            canvas = canvas,
            title = "Top 5 Modelos más reparados",
            items = models,
            left = MARGIN + colW + gap,
            top = y,
            width = colW
        )
        y = maxOf(issuesBottom, modelsBottom) + 16f

        // Completed orders list in month
        y = drawSectionHeading(
            canvas,
            "ÓRDENES REPARADAS / ENTREGADAS DEL MES (${summary.monthCompletedOrders.size})",
            MARGIN,
            y
        )
        drawOrdersTable(canvas, summary.monthCompletedOrders.take(10), MARGIN, y, contentWidth, 1)
    }

    private fun drawOrdersContinuationPage(
        canvas: Canvas,
        monthLabel: String,
        orders: List<com.example.model.RepairOrder>,
        startIndex: Int
    ) {
        val contentWidth = PAGE_WIDTH - (MARGIN * 2)
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })
        var y = drawSectionHeading(
            canvas,
            "CONTINUACIÓN DE ÓRDENES ($monthLabel)",
            MARGIN,
            36f
        )
        drawOrdersTable(canvas, orders, MARGIN, y, contentWidth, startIndex)
    }

    private fun drawKpiBox(
        canvas: Canvas,
        rect: RectF,
        label: String,
        value: String,
        bgHex: String,
        borderHex: String,
        valueHex: String
    ) {
        canvas.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(bgHex) })
        canvas.drawRoundRect(
            rect,
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(borderHex)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
        )
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(valueHex)
            textSize = 15f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(label, rect.left + 12f, rect.top + 21f, labelPaint)
        canvas.drawText(value.take(26), rect.left + 12f, rect.top + 46f, valuePaint)
    }

    private fun drawRankingColumn(
        canvas: Canvas,
        title: String,
        items: List<RankedStatItem>,
        left: Float,
        top: Float,
        width: Float
    ): Float {
        val boxHeight = 28f + (items.size.coerceAtLeast(1) * 24f) + 8f
        val rect = RectF(left, top, left + width, top + boxHeight)
        canvas.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") })
        canvas.drawRoundRect(
            rect,
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
        )
        val headPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, left + 10f, top + 19f, headPaint)

        val rowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 9.5f
        }
        val countPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        if (items.isEmpty()) {
            canvas.drawText("Sin registros", left + 10f, top + 40f, rowPaint)
        } else {
            items.forEachIndexed { idx, item ->
                val rowY = top + 39f + (idx * 24f)
                canvas.drawText("${idx + 1}. ${item.name.take(24)}", left + 10f, rowY, rowPaint)
                canvas.drawText("${item.count}x", left + width - 10f, rowY, countPaint)
            }
        }
        return rect.bottom
    }

    private fun drawOrdersTable(
        canvas: Canvas,
        orders: List<com.example.model.RepairOrder>,
        left: Float,
        startY: Float,
        width: Float,
        startIndex: Int
    ) {
        var y = startY
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        val rowTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.2f
        }
        val boldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawRect(left, y, left + width, y + 22f, headerPaint)
        canvas.drawText("ORDEN", left + 6f, y + 14f, boldPaint)
        canvas.drawText("EQUIPO / MODELO", left + 76f, y + 14f, boldPaint)
        canvas.drawText("COBRADO", left + 275f, y + 14f, boldPaint)
        canvas.drawText("REPUESTO", left + 355f, y + 14f, boldPaint)
        canvas.drawText("NETO", left + 440f, y + 14f, boldPaint)
        y += 24f

        if (orders.isEmpty()) {
            canvas.drawText("No hay órdenes completadas o entregadas en este mes.", left + 6f, y + 14f, rowTextPaint)
            return
        }

        orders.forEachIndexed { idx, order ->
            if (idx % 2 == 1) {
                canvas.drawRect(left, y, left + width, y + 22f, Paint().apply { color = Color.parseColor("#F8FAFC") })
            }
            canvas.drawText(order.orderCode, left + 6f, y + 14f, boldPaint)
            canvas.drawText(order.deviceModel.take(30), left + 76f, y + 14f, rowTextPaint)
            canvas.drawText(Formatters.formatCurrency(order.estimatedBudget), left + 275f, y + 14f, rowTextPaint)
            canvas.drawText(Formatters.formatCurrency(order.internalPartCost), left + 355f, y + 14f, rowTextPaint)
            canvas.drawText(Formatters.formatCurrency(order.netProfit), left + 440f, y + 14f, boldPaint)
            y += 22f
        }
    }

    private fun drawSectionHeading(canvas: Canvas, title: String, x: Float, y: Float): Float {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, x, y + 12f, paint)
        return y + 20f
    }
}
