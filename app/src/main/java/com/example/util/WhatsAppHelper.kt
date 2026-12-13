package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OWNERSHIP_FRP_DISCLAIMER_TEXT
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.WARRANTY_CONDITIONS_TEXT

object WhatsAppHelper {
    const val GOOGLE_ACCOUNT_RECOVERY_URL = "https://accounts.google.com/signin/recovery"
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
            appendLine("*Presupuesto total:* ${Formatters.formatCurrency(order.estimatedBudget)}")
            appendLine("*Estado de pago:* ${order.paymentStatus.label}")
            if (order.paymentStatus == PaymentStatus.SENADO) {
                appendLine("*Seña adelantada:* ${Formatters.formatCurrency(order.normalizedAdvancePayment)}")
            }
            appendLine("*Saldo restante a cobrar:* ${Formatters.formatCurrency(order.remainingBalance)}")
            appendLine()
            appendLine("*Garantía y Condiciones:*")
            appendLine(WARRANTY_CONDITIONS_TEXT)
            appendLine()
            append(OWNERSHIP_FRP_DISCLAIMER_TEXT)
        }
    }

    fun buildStatusNotificationMessage(
        order: RepairOrder,
        statusOverride: OrderStatus = order.status,
        priceOverride: Double = order.estimatedBudget,
        paymentStatusOverride: PaymentStatus = order.paymentStatus,
        advanceOverride: Double = order.advancePaymentAmount
    ): String {
        val remaining = when (paymentStatusOverride) {
            PaymentStatus.PENDIENTE -> priceOverride.coerceAtLeast(0.0)
            PaymentStatus.SENADO -> (priceOverride - advanceOverride.coerceAtLeast(0.0)).coerceAtLeast(0.0)
            PaymentStatus.PAGADO_TOTAL -> 0.0
        }
        return when (statusOverride) {
            OrderStatus.RECIBIDO,
            OrderStatus.EN_DIAGNOSTICO,
            OrderStatus.EN_REPARACION ->
                "Hola ${order.clientName}, te informamos que tu ${order.deviceModel} (Orden #${order.orderCode}) ya está siendo revisado en nuestro taller."

            OrderStatus.ESPERANDO_REPUESTO ->
                "Hola ${order.clientName}, ya gestionamos el repuesto para tu ${order.deviceModel} (Orden #${order.orderCode}). Te avisamos apenas llegue."

            OrderStatus.LISTO_PARA_ENTREGAR -> {
                val paymentDetail = when (paymentStatusOverride) {
                    PaymentStatus.PAGADO_TOTAL -> "El total (${Formatters.formatCurrency(priceOverride)}) ya figura pagado."
                    PaymentStatus.SENADO -> "El total es ${Formatters.formatCurrency(priceOverride)} (seña ${Formatters.formatCurrency(advanceOverride)}, saldo restante a abonar: ${Formatters.formatCurrency(remaining)})."
                    PaymentStatus.PENDIENTE -> "El total es ${Formatters.formatCurrency(priceOverride)}."
                }
                "Hola ${order.clientName}, ¡buenas noticias! Tu ${order.deviceModel} (Orden #${order.orderCode}) ya está reparado y probado. $paymentDetail ¡Te esperamos para retirarlo!"
            }

            OrderStatus.ENTREGADO ->
                "Hola ${order.clientName}, gracias por retirar tu ${order.deviceModel} (Orden #${order.orderCode}). Recuerda que cuentas con 30 días de garantía sobre la reparación realizada."
        }
    }

    fun formatearTelefonoWhatsApp(telefonoRaw: String): String =
        com.example.util.formatearTelefonoWhatsApp(telefonoRaw)

    fun sanitizePhoneForWhatsApp(rawPhone: String): String =
        formatearTelefonoWhatsApp(rawPhone)

    fun openWhatsAppReceipt(context: Context, order: RepairOrder): Result<Unit> =
        launchWhatsAppWithMessage(
            context = context,
            rawPhone = order.clientPhone,
            message = buildReceiptMessage(order)
        )

    fun openWhatsAppStatusNotification(
        context: Context,
        order: RepairOrder,
        statusOverride: OrderStatus = order.status,
        priceOverride: Double = order.estimatedBudget,
        paymentStatusOverride: PaymentStatus = order.paymentStatus,
        advanceOverride: Double = order.advancePaymentAmount
    ): Result<Unit> =
        launchWhatsAppWithMessage(
            context = context,
            rawPhone = order.clientPhone,
            message = buildStatusNotificationMessage(
                order = order,
                statusOverride = statusOverride,
                priceOverride = priceOverride,
                paymentStatusOverride = paymentStatusOverride,
                advanceOverride = advanceOverride
            )
        )

    fun buildRecoveryLinkWhatsAppMessage(
        clientName: String = "",
        deviceModel: String = ""
    ): String {
        val greeting = if (clientName.isNotBlank()) "¡Hola ${clientName.trim()}!" else "¡Hola!"
        val deviceMention = if (deviceModel.isNotBlank()) " de tu ${deviceModel.trim()}" else " de tu equipo"
        return buildString {
            appendLine("$greeting Te enviamos el enlace oficial de Google para recuperar tu cuenta$deviceMention desde otro celular o PC:")
            appendLine()
            appendLine(GOOGLE_ACCOUNT_RECOVERY_URL)
            appendLine()
            appendLine("Pasos rápidos:")
            appendLine("1. Coloca tu chip SIM en otro teléfono para recibir el código por SMS (o usa tu correo alternativo).")
            appendLine("2. Restablece tu contraseña desde ese enlace oficial.")
            append("3. Importante: si cambiaste la contraseña recién, espera 24 horas antes de iniciar sesión en el equipo formateado.")
        }
    }

    fun openWhatsAppRecoveryLink(
        context: Context,
        rawPhone: String,
        clientName: String = "",
        deviceModel: String = ""
    ): Result<Unit> {
        val message = buildRecoveryLinkWhatsAppMessage(clientName = clientName, deviceModel = deviceModel)
        val numeroFormateado = formatearTelefonoWhatsApp(rawPhone)
        val encodedText = Uri.encode(message)
        val uri = if (numeroFormateado.isNotBlank()) {
            Uri.parse("https://api.whatsapp.com/send?phone=$numeroFormateado&text=$encodedText")
        } else {
            Uri.parse("https://api.whatsapp.com/send?text=$encodedText")
        }
        return launchWhatsAppUri(context, uri)
    }

    fun buildTrackingLinkMessage(
        order: RepairOrder,
        trackingUrl: String = com.example.model.TrackingLinkHelper.buildTrackingUrl(order.orderCode)
    ): String {
        return buildString {
            appendLine("¡Hola ${order.clientName}! Desde *TallerFix* te compartimos el enlace para seguir el estado de tu *${order.deviceModel}* en tiempo real 📱🔧")
            appendLine()
            appendLine("*Código de orden:* ${order.orderCode}")
            appendLine("*Estado actual:* ${order.status.label}")
            appendLine()
            appendLine("Consulta el avance aquí:")
            append(trackingUrl)
        }
    }

    fun openWhatsAppTrackingLink(
        context: Context,
        order: RepairOrder,
        trackingUrl: String = com.example.model.TrackingLinkHelper.buildTrackingUrl(order.orderCode)
    ): Result<Unit> =
        launchWhatsAppWithMessage(
            context = context,
            rawPhone = order.clientPhone,
            message = buildTrackingLinkMessage(order = order, trackingUrl = trackingUrl)
        )

    fun buildBudgetQuoteWhatsAppMessage(
        calculation: com.example.model.BudgetCalculationResult,
        descriptionHint: String = ""
    ): String {
        val descLine = descriptionHint.trim().takeIf { it.isNotBlank() }?.let { "*Servicio / equipo:* $it\n" }.orEmpty()
        return buildString {
            appendLine("¡Hola! Te compartimos el presupuesto estimado de *TallerFix* 📱🔧")
            appendLine()
            if (descLine.isNotEmpty()) append(descLine)
            appendLine("*Medio de pago:* ${calculation.method.label}")
            if (calculation.installments > 1) {
                appendLine("*Plan:* ${calculation.installments} cuotas de *${Formatters.formatCurrency(calculation.installmentAmount)}*")
            }
            appendLine("*Total final:* ${Formatters.formatCurrency(calculation.totalToCharge)}")
            appendLine()
            append("¿Confirmamos para coordinar la reparación?")
        }
    }

    fun openWhatsAppBudgetQuote(
        context: Context,
        message: String,
        rawPhone: String = ""
    ): Result<Unit> {
        val numeroFormateado = formatearTelefonoWhatsApp(rawPhone)
        val encodedText = Uri.encode(message)
        val uri = if (numeroFormateado.isNotBlank()) {
            Uri.parse("https://api.whatsapp.com/send?phone=$numeroFormateado&text=$encodedText")
        } else {
            Uri.parse("https://api.whatsapp.com/send?text=$encodedText")
        }
        return launchWhatsAppUri(context, uri)
    }

    private fun launchWhatsAppWithMessage(
        context: Context,
        rawPhone: String,
        message: String
    ): Result<Unit> {
        val numeroFormateado = formatearTelefonoWhatsApp(rawPhone)
        if (numeroFormateado.isBlank()) {
            return Result.failure(IllegalArgumentException("El número de teléfono del cliente no es válido."))
        }
        val encodedText = Uri.encode(message)
        val uri = Uri.parse("https://api.whatsapp.com/send?phone=$numeroFormateado&text=$encodedText")
        return launchWhatsAppUri(context, uri)
    }

    private fun launchWhatsAppUri(context: Context, uri: Uri): Result<Unit> {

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

fun formatearTelefonoWhatsApp(telefonoRaw: String): String {
    val trimmed = telefonoRaw.trim()
    val hasExplicitForeignPlus = trimmed.startsWith("+") &&
        !trimmed.removePrefix("+").trimStart().startsWith("54")

    val rawDigits = telefonoRaw.filter { it.isDigit() }
    if (rawDigits.isEmpty()) return ""

    val digits = rawDigits.dropWhile { it == '0' }
    if (digits.isEmpty()) return ""

    if (hasExplicitForeignPlus) {
        return digits
    }

    if (digits.startsWith("54")) {
        val after54 = digits.removePrefix("54").dropWhile { it == '0' }
        if (after54.isEmpty()) return digits
        val localDigits = if (after54.startsWith("9")) after54.drop(1) else after54
        val cleanedLocal = removeArgentine15Prefix(localDigits)
        return "549$cleanedLocal"
    }

    val without15 = removeArgentine15Prefix(digits)
    if (without15 != digits) {
        return "549$without15"
    }

    if (isLikelyForeignNumber(digits)) {
        return digits
    }

    if (digits.length == 10 || digits.startsWith("11")) {
        return "549$digits"
    }

    return digits
}

private fun removeArgentine15Prefix(local: String): String {
    if (local.length == 12) {
        if (local.startsWith("11") && local.substring(2, 4) == "15") {
            return "11" + local.substring(4)
        }
        val isInteriorAreaStart = (local[0] == '2' && local[1] in '2'..'9') ||
            (local[0] == '3' && local[1] in '3'..'8')
        if (isInteriorAreaStart) {
            if (local.substring(3, 5) == "15") {
                return local.substring(0, 3) + local.substring(5)
            }
            if (local.substring(4, 6) == "15") {
                return local.substring(0, 4) + local.substring(6)
            }
        }
    }
    return local
}

private fun isLikelyForeignNumber(digits: String): Boolean {
    if (digits.length > 11) return true
    if (digits.length == 11) {
        if (digits.startsWith("1") && !digits.startsWith("11")) return true
        val knownCountryPrefixes = listOf(
            "55", "56", "591", "595", "598", "51", "52", "53",
            "57", "58", "593", "34", "39", "44", "49"
        )
        if (knownCountryPrefixes.any { digits.startsWith(it) }) return true
    }
    return false
}
