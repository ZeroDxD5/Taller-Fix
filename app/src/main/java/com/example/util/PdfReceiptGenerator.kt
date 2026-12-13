package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OWNERSHIP_FRP_DISCLAIMER_TEXT
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.WARRANTY_CONDITIONS_TEXT
import java.io.File
import java.io.FileOutputStream

object PdfReceiptGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun generateAndShareReceipt(context: Context, order: RepairOrder): Result<File> {
        return runCatching {
            val file = generatePdfFile(context, order)
            sharePdfFile(context, file, order.orderCode)
            file
        }
    }

    fun generatePdfFile(context: Context, order: RepairOrder): File {
        val receiptsDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val outputFile = File(receiptsDir, "TallerFix_${order.orderCode}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawReceipt(canvas, order)

        document.finishPage(page)
        FileOutputStream(outputFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        return outputFile
    }

    private fun sharePdfFile(context: Context, file: File, orderCode: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Comprobante TallerFix - $orderCode")
            putExtra(Intent.EXTRA_TEXT, "Adjunto comprobante de reparación $orderCode emitido por TallerFix.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Compartir comprobante PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawReceipt(canvas: Canvas, order: RepairOrder) {
        val contentWidth = PAGE_WIDTH - (MARGIN * 2)

        val bgWhite = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgWhite)

        // Header banner
        val headerPaint = Paint().apply { color = Color.parseColor("#0F4C81") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 106f, headerPaint)

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("TallerFix", MARGIN, 46f, brandPaint)

        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 11.5f
        }
        canvas.drawText("COMPROBANTE DE RECEPCIÓN Y REPARACIÓN", MARGIN, 68f, subtitlePaint)
        canvas.drawText(
            "Ingreso: ${Formatters.formatDateTime(order.createdAtMillis)}",
            MARGIN,
            86f,
            subtitlePaint
        )

        // Order code pill on right side of header
        val codeBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val badgeRect = RectF(PAGE_WIDTH - MARGIN - 138f, 28f, PAGE_WIDTH - MARGIN, 78f)
        canvas.drawRoundRect(badgeRect, 8f, 8f, codeBadgePaint)

        val codeLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("N° DE ORDEN", badgeRect.centerX(), 44f, codeLabelPaint)

        val codeValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(order.orderCode, badgeRect.centerX(), 66f, codeValuePaint)

        var y = 126f

        // Section: Datos del cliente y equipo
        y = drawSectionTitle(canvas, "DATOS DEL CLIENTE Y EQUIPO", MARGIN, y)
        val infoBoxTop = y
        val col2X = MARGIN + contentWidth / 2f + 8f

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11.5f
        }

        val infoCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val infoBoxHeight = 96f
        val infoRect = RectF(MARGIN, infoBoxTop, PAGE_WIDTH - MARGIN, infoBoxTop + infoBoxHeight)
        canvas.drawRoundRect(infoRect, 8f, 8f, infoCardPaint)
        canvas.drawRoundRect(infoRect, 8f, 8f, borderPaint)

        canvas.drawText("CLIENTE", MARGIN + 12f, infoBoxTop + 20f, labelPaint)
        canvas.drawText(order.clientName.take(30), MARGIN + 12f, infoBoxTop + 36f, valuePaint)

        canvas.drawText("TELÉFONO / WHATSAPP", col2X, infoBoxTop + 20f, labelPaint)
        canvas.drawText(order.clientPhone.take(26), col2X, infoBoxTop + 36f, valuePaint)

        canvas.drawText("MODELO DEL CELULAR", MARGIN + 12f, infoBoxTop + 60f, labelPaint)
        canvas.drawText(order.deviceModel.take(30), MARGIN + 12f, infoBoxTop + 76f, valuePaint)

        canvas.drawText("ENTREGA ESTIMADA / ESTADO", col2X, infoBoxTop + 60f, labelPaint)
        canvas.drawText(
            "${Formatters.formatDate(order.estimatedDeliveryMillis)} • ${order.status.label}",
            col2X,
            infoBoxTop + 76f,
            valuePaint
        )

        y = infoBoxTop + infoBoxHeight + 18f

        // Section: Falla reportada y Trabajo realizado
        y = drawSectionTitle(canvas, "FALLA REPORTADA POR EL CLIENTE", MARGIN, y)
        y = drawWrappedTextBox(canvas, order.reportedIssue.ifBlank { "Sin detalle" }, MARGIN, y, contentWidth, bodyPaint)
        y += 14f

        if (order.repairNotes.isNotBlank()) {
            y = drawSectionTitle(canvas, "TRABAJO REALIZADO / QUÉ SE REPARÓ", MARGIN, y)
            y = drawWrappedTextBox(canvas, order.repairNotes.trim(), MARGIN, y, contentWidth, bodyPaint)
            y += 14f
        }

        // Section: Chequeo de funciones al recibir
        y = drawSectionTitle(canvas, "CHEQUEO DE FUNCIONES AL RECIBIR", MARGIN, y)

        val items = CheckItemKey.entries
        val cellGap = 10f
        val cellWidth = (contentWidth - cellGap) / 2f
        val cellHeight = 30f

        items.forEachIndexed { index, item ->
            val col = index % 2
            val row = index / 2
            val left = MARGIN + col * (cellWidth + cellGap)
            val top = y + row * (cellHeight + 8f)
            val rect = RectF(left, top, left + cellWidth, top + cellHeight)

            val checkStatus = order.receptionCheck[item] ?: CheckStatus.SIN_PROBAR
            val (bgHex, fgHex) = when (checkStatus) {
                CheckStatus.FUNCIONA -> "#DCFCE7" to "#14532D"
                CheckStatus.NO_FUNCIONA -> "#FEE2E2" to "#7F1D1D"
                CheckStatus.SIN_PROBAR -> "#E2E8F0" to "#1E293B"
            }

            val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FFFFFF")
            }
            canvas.drawRoundRect(rect, 6f, 6f, rowBgPaint)
            canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

            val itemLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(item.label, left + 10f, top + 19f, itemLabelPaint)

            val pillWidth = 86f
            val pillRect = RectF(rect.right - pillWidth - 6f, top + 5f, rect.right - 6f, rect.bottom - 5f)
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(bgHex) }
            canvas.drawRoundRect(pillRect, 4f, 4f, pillPaint)

            val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(fgHex)
                textSize = 9.5f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(checkStatus.label, pillRect.centerX(), top + 18.5f, pillTextPaint)
        }

        val totalRows = (items.size + 1) / 2
        y += totalRows * (cellHeight + 8f) + 14f

        // Section: Presupuesto y Estado de Pago (never includes internal part cost!)
        val budgetBoxHeight = if (order.paymentStatus == PaymentStatus.SENADO) 78f else 62f
        val budgetRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + budgetBoxHeight)
        val budgetBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#ECFDF5") }
        val budgetBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15803D")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRoundRect(budgetRect, 8f, 8f, budgetBgPaint)
        canvas.drawRoundRect(budgetRect, 8f, 8f, budgetBorderPaint)

        val budgetTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14532D")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("TOTAL PRESUPUESTO", MARGIN + 14f, y + 22f, budgetTitlePaint)

        val budgetSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Estado de pago: ${order.paymentStatus.label}", MARGIN + 14f, y + 38f, budgetSubPaint)
        if (order.paymentStatus == PaymentStatus.SENADO) {
            canvas.drawText(
                "Seña adelantada: ${Formatters.formatCurrency(order.normalizedAdvancePayment)}",
                MARGIN + 14f,
                y + 54f,
                budgetSubPaint
            )
        }

        val budgetAmountPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15803D")
            textSize = 16f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(
            Formatters.formatCurrency(order.estimatedBudget),
            PAGE_WIDTH - MARGIN - 14f,
            y + 24f,
            budgetAmountPaint
        )

        val balancePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (order.remainingBalance > 0.0) Color.parseColor("#0F4C81") else Color.parseColor("#15803D")
            textSize = 11f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(
            "SALDO RESTANTE: ${Formatters.formatCurrency(order.remainingBalance)}",
            PAGE_WIDTH - MARGIN - 14f,
            y + budgetBoxHeight - 14f,
            balancePaint
        )

        y += budgetBoxHeight + 12f

        val signatureBitmap = decodeSignatureBitmap(order.clientSignatureBase64)
        if (signatureBitmap != null) {
            val sigBoxHeight = 62f
            val sigRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + sigBoxHeight)
            val sigBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF") }
            canvas.drawRoundRect(sigRect, 8f, 8f, sigBgPaint)
            canvas.drawRoundRect(sigRect, 8f, 8f, borderPaint)

            val sigTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F4C81")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText("CONFORMIDAD Y FIRMA DEL CLIENTE", MARGIN + 12f, y + 15f, sigTitlePaint)

            val sigMetaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 9.5f
            }
            canvas.drawText("Firmó: ${order.clientName.take(28)}", MARGIN + 12f, y + 32f, sigMetaPaint)
            canvas.drawText(
                "Fecha: ${Formatters.formatDate(order.updatedAtMillis)}",
                MARGIN + 12f,
                y + 46f,
                sigMetaPaint
            )

            val maxImgW = 190f
            val maxImgH = 44f
            val scale = minOf(
                maxImgW / signatureBitmap.width.coerceAtLeast(1),
                maxImgH / signatureBitmap.height.coerceAtLeast(1)
            )
            val drawW = (signatureBitmap.width * scale).coerceAtLeast(24f)
            val drawH = (signatureBitmap.height * scale).coerceAtLeast(16f)
            val imgLeft = PAGE_WIDTH - MARGIN - 14f - drawW
            val imgTop = y + (sigBoxHeight - drawH) / 2f
            val destRect = RectF(imgLeft, imgTop, imgLeft + drawW, imgTop + drawH)
            canvas.drawBitmap(signatureBitmap, null, destRect, null)
            signatureBitmap.recycle()

            y += sigBoxHeight + 12f
        }

        // Warranty & ownership/FRP disclaimer footer box (dynamically sized to prevent clipping)
        val footerText = "$WARRANTY_CONDITIONS_TEXT\n$OWNERSHIP_FRP_DISCLAIMER_TEXT"
        val warrantyBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#78350F")
            textSize = 9.5f
        }
        val warrantyLayout = StaticLayout.Builder
            .obtain(footerText, 0, footerText.length, warrantyBodyPaint, (contentWidth - 24f).toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        val footerBoxHeight = (warrantyLayout.height + 34f).coerceAtLeast(80f)
        val warrantyY = maxOf(y, PAGE_HEIGHT - 28f - footerBoxHeight)
        val warrantyRect = RectF(MARGIN, warrantyY, PAGE_WIDTH - MARGIN, warrantyY + footerBoxHeight)
        val warrantyBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF3C7") }
        val warrantyBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D97706")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(warrantyRect, 8f, 8f, warrantyBgPaint)
        canvas.drawRoundRect(warrantyRect, 8f, 8f, warrantyBorderPaint)

        val warrantyTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#78350F")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("GARANTÍA, TITULARIDAD Y CONDICIONES", MARGIN + 12f, warrantyY + 18f, warrantyTitlePaint)

        canvas.save()
        canvas.translate(MARGIN + 12f, warrantyY + 25f)
        warrantyLayout.draw(canvas)
        canvas.restore()
    }

    private fun decodeSignatureBitmap(signatureBase64: String): android.graphics.Bitmap? {
        val trimmed = signatureBase64.trim()
        if (trimmed.isEmpty()) return null
        val cleanPayload = trimmed.substringAfter("base64,", trimmed)
        return runCatching {
            val bytes = android.util.Base64.decode(cleanPayload, android.util.Base64.DEFAULT)
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    private fun drawSectionTitle(canvas: Canvas, title: String, x: Float, y: Float): Float {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(title, x, y + 12f, paint)
        return y + 20f
    }

    private fun drawWrappedTextBox(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        textPaint: TextPaint
    ): Float {
        val innerWidth = (width - 24f).toInt().coerceAtLeast(100)
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, textPaint, innerWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        val boxHeight = (layout.height + 20f).coerceAtLeast(38f)
        val rect = RectF(x, y, x + width, y + boxHeight)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 8f, 8f, bgPaint)
        canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

        canvas.save()
        canvas.translate(x + 12f, y + 10f)
        layout.draw(canvas)
        canvas.restore()

        return y + boxHeight
    }
}
