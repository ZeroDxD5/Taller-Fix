package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import com.example.model.RepairOrder
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object WorkshopLabelGenerator {
    private const val DESIGN_WIDTH = 900f
    private const val DESIGN_HEIGHT = 540f
    private const val PDF_PAGE_WIDTH = 450
    private const val PDF_PAGE_HEIGHT = 270

    fun generateLabelBitmap(order: RepairOrder): Bitmap {
        val bitmap = Bitmap.createBitmap(
            DESIGN_WIDTH.toInt(),
            DESIGN_HEIGHT.toInt(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawLabel(canvas, DESIGN_WIDTH, DESIGN_HEIGHT, order)
        return bitmap
    }

    fun generateLabelImageFile(context: Context, order: RepairOrder): File {
        val labelsDir = File(context.cacheDir, "labels").apply { mkdirs() }
        val outputFile = File(labelsDir, "Etiqueta_${order.orderCode}.png")
        val bitmap = generateLabelBitmap(order)
        try {
            FileOutputStream(outputFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        } finally {
            bitmap.recycle()
        }
        return outputFile
    }

    fun generateLabelPdfFile(context: Context, order: RepairOrder): File {
        val labelsDir = File(context.cacheDir, "labels").apply { mkdirs() }
        val outputFile = File(labelsDir, "Etiqueta_${order.orderCode}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PDF_PAGE_WIDTH, PDF_PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawLabel(page.canvas, PDF_PAGE_WIDTH.toFloat(), PDF_PAGE_HEIGHT.toFloat(), order)
        document.finishPage(page)

        FileOutputStream(outputFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        return outputFile
    }

    fun shareLabelImage(context: Context, order: RepairOrder): Result<File> = runCatching {
        val file = generateLabelImageFile(context, order)
        shareFile(
            context = context,
            file = file,
            mimeType = "image/png",
            subject = "Etiqueta de taller ${order.orderCode}",
            chooserTitle = "Compartir etiqueta como imagen"
        )
        file
    }

    fun shareLabelPdf(context: Context, order: RepairOrder): Result<File> = runCatching {
        val file = generateLabelPdfFile(context, order)
        shareFile(
            context = context,
            file = file,
            mimeType = "application/pdf",
            subject = "Etiqueta de taller ${order.orderCode}",
            chooserTitle = "Compartir etiqueta en PDF"
        )
        file
    }

    fun printLabel(context: Context, order: RepairOrder): Result<Unit> = runCatching {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: error("Servicio de impresión no disponible en este dispositivo.")
        val jobName = "TallerFix_Etiqueta_${order.orderCode}"
        val adapter = LabelPrintDocumentAdapter(context, order)
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A6.asLandscape())
            .build()
        printManager.print(jobName, adapter, attributes)
    }

    private fun shareFile(
        context: Context,
        file: File,
        mimeType: String,
        subject: String,
        chooserTitle: String
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawLabel(canvas: Canvas, width: Float, height: Float, order: RepairOrder) {
        canvas.save()
        canvas.scale(width / DESIGN_WIDTH, height / DESIGN_HEIGHT)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, DESIGN_WIDTH, DESIGN_HEIGHT, bgPaint)

        // Outer label border
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val outerRect = RectF(16f, 16f, DESIGN_WIDTH - 16f, DESIGN_HEIGHT - 16f)
        canvas.drawRoundRect(outerRect, 24f, 24f, outerBorderPaint)

        // Header strip
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
        }
        val headerRect = RectF(28f, 28f, DESIGN_WIDTH - 28f, 108f)
        canvas.drawRoundRect(headerRect, 16f, 16f, headerPaint)

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("TALLERFIX", 52f, 76f, brandPaint)

        val headerTagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 22f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ETIQUETA DE EQUIPO", DESIGN_WIDTH - 52f, 75f, headerTagPaint)

        // Order Code High-Visibility Box
        val codeBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EFF6FF")
        }
        val codeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val codeRect = RectF(36f, 126f, DESIGN_WIDTH - 36f, 250f)
        canvas.drawRoundRect(codeRect, 16f, 16f, codeBoxPaint)
        canvas.drawRoundRect(codeRect, 16f, 16f, codeBorderPaint)

        val codeCaptionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
            textSize = 20f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CÓDIGO DE ORDEN", DESIGN_WIDTH / 2f, 158f, codeCaptionPaint)

        val codeValuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 68f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(order.orderCode, DESIGN_WIDTH / 2f, 228f, codeValuePaint)

        // Device Model Box
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valueLargePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val infoBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        val infoBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        val detailsRect = RectF(36f, 268f, DESIGN_WIDTH - 36f, DESIGN_HEIGHT - 36f)
        canvas.drawRoundRect(detailsRect, 16f, 16f, infoBoxPaint)
        canvas.drawRoundRect(detailsRect, 16f, 16f, infoBorderPaint)

        canvas.drawText("MODELO DEL EQUIPO", 60f, 304f, labelPaint)
        drawSingleLineEllipsized(
            canvas = canvas,
            text = order.deviceModel.ifBlank { "Sin modelo" },
            paint = valueLargePaint,
            x = 60f,
            y = 314f,
            maxWidth = DESIGN_WIDTH - 120f
        )

        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 2f
        }
        canvas.drawLine(60f, 372f, DESIGN_WIDTH - 60f, 372f, dividerPaint)

        // Two-column bottom row: Cliente & Entrega estimada
        val leftColWidth = 460f
        val rightColX = 540f

        canvas.drawText("CLIENTE", 60f, 406f, labelPaint)
        val clientPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawSingleLineEllipsized(
            canvas = canvas,
            text = order.clientName.ifBlank { "Sin nombre" },
            paint = clientPaint,
            x = 60f,
            y = 416f,
            maxWidth = leftColWidth
        )
        if (order.clientPhone.isNotBlank()) {
            val phonePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 22f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            drawSingleLineEllipsized(
                canvas = canvas,
                text = order.clientPhone,
                paint = phonePaint,
                x = 60f,
                y = 458f,
                maxWidth = leftColWidth
            )
        }

        canvas.drawText("ENTREGA ESTIMADA", rightColX, 406f, labelPaint)
        val deliveryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 32f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(
            Formatters.formatDate(order.estimatedDeliveryMillis),
            rightColX,
            452f,
            deliveryPaint
        )

        canvas.restore()
    }

    private fun drawSingleLineEllipsized(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        maxWidth: Float
    ) {
        val ellipsized = TextUtils.ellipsize(text, paint, maxWidth, TextUtils.TruncateAt.END)
        val layout = StaticLayout.Builder
            .obtain(ellipsized, 0, ellipsized.length, paint, maxWidth.toInt().coerceAtLeast(50))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(1)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private class LabelPrintDocumentAdapter(
        private val context: Context,
        private val order: RepairOrder
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback?,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("Etiqueta_${order.orderCode}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback?.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor?,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onWriteCancelled()
                return
            }
            if (destination == null) {
                callback?.onWriteFailed("Destino de impresión inválido.")
                return
            }
            runCatching {
                val pdfFile = generateLabelPdfFile(context, order)
                FileInputStream(pdfFile).use { input ->
                    FileOutputStream(destination.fileDescriptor).use { output ->
                        input.copyTo(output)
                    }
                }
            }.fold(
                onSuccess = {
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                },
                onFailure = { err ->
                    callback?.onWriteFailed(err.localizedMessage ?: "Error al generar etiqueta.")
                }
            )
        }
    }
}
