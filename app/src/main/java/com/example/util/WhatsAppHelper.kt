package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.RepairOrder
import com.example.model.WARRANTY_CONDITIONS_TEXT

object WhatsAppHelper {
    fun buildReceiptMessage(order: RepairOrder): String {
        val checkSummary = CheckItemKey.entries.joinToString(separator = "\n") { item ->
            val status = order.receptionCheck[item] ?: CheckStatus.SIN_PROBAR
            val icon = when (status) {
                CheckStatus.FUNCIONA -> "✅"
                CheckStatus.NO_FUNCIONA -> "❌"
                CheckStatus.SIN_PROBAR -> "⚪"
            }
            "• ${item.label}: $icon ${status.label}"
        }

        val repairSection = if (order.repairNotes.isNotBlank()) {
            "\n*Trabajo realizado:* ${order.repairNotes.trim()}"
        } else {
            ""
        }

        return buildString {
            appendLine("¡Hola ${order.clientName}! Te saludamos de *TallerFix* 📱🔧")
            appendLine()
            appendLine("*Comprobante de Orden:* ${order.orderCode}")
            appendLine("*Fecha de ingreso:* ${Formatters.formatDateTime(order.createdAtMillis)}")
            appendLine("*Equipo:* ${order.deviceModel}")
            appendLine("*Falla reportada:* ${order.reportedIssue}")
            append("*Estado actual:* ${order.status.label}")
            if (repairSection.isNotEmpty()) {
                append(repairSection)
            }
            appendLine()
            appendLine()
            appendLine("*Chequeo de recepción:*")
            appendLine(checkSummary)
            appendLine()
            appendLine("*Entrega estimada:* ${Formatters.formatDate(order.estimatedDeliveryMillis)}")
            appendLine("*Presupuesto estimado:* ${Formatters.formatCurrency(order.estimatedBudget)}")
            appendLine()
            appendLine("*Garantía y Condiciones:*")
            append(WARRANTY_CONDITIONS_TEXT)
        }
    }

    fun sanitizePhoneForWhatsApp(rawPhone: String): String {
        val digitsOnly = rawPhone.filter { it.isDigit() }
        return digitsOnly
    }

    fun openWhatsAppReceipt(context: Context, order: RepairOrder): Result<Unit> {
        val sanitizedPhone = sanitizePhoneForWhatsApp(order.clientPhone)
        if (sanitizedPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("El número de teléfono del cliente no es válido."))
        }
        val message = buildReceiptMessage(order)
        val encodedText = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$sanitizedPhone?text=$encodedText")

        val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val installedWhatsApp = findInstalledWhatsAppPackage(context.packageManager)
        if (installedWhatsApp != null) {
            baseIntent.setPackage(installedWhatsApp)
        }

        return try {
            context.startActivity(baseIntent)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            // Fallback without package restriction (opens browser or any capable handler)
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
                Result.success(Unit)
            } catch (_: ActivityNotFoundException) {
                Result.failure(
                    IllegalStateException("No se encontró WhatsApp ni un navegador para abrir el enlace.")
                )
            }
        }
    }

    private fun findInstalledWhatsAppPackage(pm: PackageManager): String? {
        val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
        return candidates.firstOrNull { pkg ->
            runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
        }
    }
}
