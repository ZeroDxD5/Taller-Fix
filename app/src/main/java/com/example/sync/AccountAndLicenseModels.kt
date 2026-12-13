package com.example.sync

import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.util.Formatters
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object PlanLimits {
    const val FREE_ACTIVE_ORDERS_LIMIT = 15

    fun countActiveOrders(orders: List<RepairOrder>): Int =
        orders.count { it.status != OrderStatus.ENTREGADO }

    fun canCreateOrder(activeOrdersCount: Int, isVipActive: Boolean): Boolean =
        isVipActive || activeOrdersCount < FREE_ACTIVE_ORDERS_LIMIT
}

enum class ProLockedFeature(
    val title: String,
    val description: String
) {
    UNLIMITED_ORDERS(
        title = "Órdenes ilimitadas",
        description = "Superaste las 15 órdenes activas del Plan Gratuito. Activa TallerFix PRO para crear órdenes sin límites."
    ),
    MONTHLY_REPORTS(
        title = "Reportes Mensuales y PDF",
        description = "Accede a estadísticas financieras completas, Top 5 fallas/modelos y exportación en PDF con TallerFix PRO."
    ),
    CASHFLOW(
        title = "Control de Caja y Gastos",
        description = "Registra ingresos extra, gastos del taller y consulta tu saldo real en caja por día o por mes con TallerFix PRO."
    ),
    WEB_COMPARATOR(
        title = "Comparador Web de Repuestos",
        description = "Busca y compara precios en múltiples proveedores en segundos con TallerFix PRO."
    ),
    CLOUD_AUTO_SYNC(
        title = "Sincronización automática en la nube",
        description = "Sincroniza automáticamente tus órdenes, stock y caja en todos tus dispositivos con Supabase."
    )
}

data class SupabaseAuthSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: String = "",
    val email: String = "",
    val loggedInAtMillis: Long = 0L
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && userId.isNotBlank()
}

data class VipLicenseState(
    val isVip: Boolean = false,
    val codigo: String = "",
    val tipo: String = "",
    val fechaVencimientoMillis: Long? = null,
    val linkedUserId: String = "",
    val linkedDeviceId: String = "",
    val validatedAtMillis: Long = 0L
) {
    val isLifetime: Boolean
        get() {
            val normalized = tipo.trim().uppercase(Locale.ROOT)
            return normalized == "DE_POR_VIDA" ||
                normalized == "VITALICIA" ||
                normalized == "LIFETIME"
        }

    val isMonthly: Boolean
        get() {
            val normalized = tipo.trim().uppercase(Locale.ROOT)
            return normalized == "MENSUAL" || normalized == "MONTHLY"
        }

    fun isCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!isVip || codigo.isBlank()) return false
        if (isLifetime) return true
        val expiry = fechaVencimientoMillis ?: return false
        return expiry > nowMillis
    }

    fun isExpiredMonthly(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!isVip || !isMonthly) return false
        val expiry = fechaVencimientoMillis ?: return true
        return expiry <= nowMillis
    }

    fun statusHeadline(nowMillis: Long = System.currentTimeMillis()): String =
        if (isCurrentlyActive(nowMillis)) "TallerFix VIP Activo ✓" else "Plan Gratuito"

    fun statusDetail(nowMillis: Long = System.currentTimeMillis()): String = when {
        isCurrentlyActive(nowMillis) && isLifetime -> "Licencia De Por Vida"
        isCurrentlyActive(nowMillis) && fechaVencimientoMillis != null ->
            "Vence el: ${Formatters.formatDate(fechaVencimientoMillis)}"
        isExpiredMonthly(nowMillis) && fechaVencimientoMillis != null ->
            "Licencia mensual vencida el ${Formatters.formatDate(fechaVencimientoMillis)}"
        else -> "Hasta ${PlanLimits.FREE_ACTIVE_ORDERS_LIMIT} órdenes activas gratis"
    }
}

data class VipTrialState(
    val hasRecord: Boolean = false,
    val deviceId: String = "",
    val userId: String = "",
    val startedAtMillis: Long = 0L,
    val endsAtMillis: Long = 0L,
    val lastCheckedAtMillis: Long = 0L
) {
    fun isCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        hasRecord && endsAtMillis > nowMillis

    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean =
        hasRecord && endsAtMillis in 1L..nowMillis

    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int =
        VipTrialEvaluator.remainingDays(endsAtMillis, nowMillis)

    fun activeBannerText(nowMillis: Long = System.currentTimeMillis()): String {
        val days = remainingDays(nowMillis)
        val unit = if (days == 1) "día" else "días"
        return "Prueba Gratuita VIP Activa: te quedan $days $unit"
    }
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

sealed interface LicenseUiState {
    data object Idle : LicenseUiState
    data object Loading : LicenseUiState
    data class Success(val message: String) : LicenseUiState
    data class Error(val message: String) : LicenseUiState
}

@JsonClass(generateAdapter = true)
data class SupabaseAuthUserDto(
    val id: String = "",
    val email: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponseDto(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    val user: SupabaseAuthUserDto? = null,
    val id: String? = null,
    val email: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteLicenseDto(
    val codigo: String = "",
    val tipo: String = "MENSUAL",
    val activa: Boolean = false,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "device_id") val deviceId: String? = null,
    @Json(name = "fecha_vencimiento") val fechaVencimiento: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteVipTrialDto(
    val id: String? = null,
    @Json(name = "device_id") val deviceId: String = "",
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "fecha_inicio") val fechaInicio: String? = null,
    @Json(name = "fecha_fin") val fechaFin: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteVipTrialInsertDto(
    @Json(name = "device_id") val deviceId: String,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "fecha_inicio") val fechaInicio: String,
    @Json(name = "fecha_fin") val fechaFin: String
)

object VipTrialEvaluator {
    const val TRIAL_DURATION_DAYS = 15
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    const val TRIAL_DURATION_MILLIS = TRIAL_DURATION_DAYS * DAY_MILLIS

    fun formatIsoUtc(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(java.util.Date(millis))
    }

    fun buildNewTrialInsert(
        deviceId: String,
        userId: String?,
        nowMillis: Long = System.currentTimeMillis()
    ): RemoteVipTrialInsertDto {
        val endMillis = nowMillis + TRIAL_DURATION_MILLIS
        return RemoteVipTrialInsertDto(
            deviceId = deviceId.trim(),
            userId = userId?.trim()?.ifBlank { null },
            fechaInicio = formatIsoUtc(nowMillis),
            fechaFin = formatIsoUtc(endMillis)
        )
    }

    fun fromRemoteDto(
        dto: RemoteVipTrialDto,
        nowMillis: Long = System.currentTimeMillis()
    ): VipTrialState {
        val startMillis = LicenseValidator.parseExpiryMillis(dto.fechaInicio) ?: nowMillis
        val endMillis = LicenseValidator.parseExpiryMillis(dto.fechaFin) ?: 0L
        return VipTrialState(
            hasRecord = true,
            deviceId = dto.deviceId.trim(),
            userId = dto.userId?.trim().orEmpty(),
            startedAtMillis = startMillis,
            endsAtMillis = endMillis,
            lastCheckedAtMillis = nowMillis
        )
    }

    fun remainingDays(
        endsAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        val diff = endsAtMillis - nowMillis
        if (diff <= 0L) return 0
        return ((diff + DAY_MILLIS - 1L) / DAY_MILLIS).toInt().coerceAtLeast(1)
    }
}

sealed interface LicenseValidationResult {
    data class Valid(val license: VipLicenseState) : LicenseValidationResult
    data class Invalid(val reason: String) : LicenseValidationResult
}

object LicenseValidator {
    fun parseExpiryMillis(raw: String?): Long? {
        val clean = raw?.trim().orEmpty()
        if (clean.isBlank()) return null

        clean.toLongOrNull()?.let { numeric ->
            return if (numeric in 1_000_000_000L..9_999_999_999L) numeric * 1000L else numeric
        }

        // Date-only format YYYY-MM-DD -> inclusive through end of local day (23:59:59.999)
        if (Regex("""^\d{4}-\d{2}-\d{2}$""").matches(clean)) {
            val parts = clean.split("-")
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[0].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            return cal.timeInMillis
        }

        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }.parse(clean)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    fun validateRow(
        dto: RemoteLicenseDto,
        currentUserId: String,
        nowMillis: Long = System.currentTimeMillis(),
        currentDeviceId: String = ""
    ): LicenseValidationResult {
        val cleanCode = dto.codigo.trim().uppercase(Locale.ROOT)
        if (cleanCode.isBlank()) {
            return LicenseValidationResult.Invalid("Código de licencia inválido.")
        }
        if (!dto.activa) {
            return LicenseValidationResult.Invalid("Esta licencia no está activa.")
        }
        val cleanCurrentUid = currentUserId.trim()
        if (cleanCurrentUid.isBlank()) {
            return LicenseValidationResult.Invalid("Inicia sesión en Mi Cuenta TallerFix para vincular la licencia.")
        }
        val assignedUid = dto.userId?.trim().orEmpty()
        if (assignedUid.isNotBlank() && assignedUid != cleanCurrentUid) {
            return LicenseValidationResult.Invalid("Esta licencia ya está vinculada a otra cuenta de usuario.")
        }
        val cleanCurrentDevice = currentDeviceId.trim()
        val assignedDeviceId = dto.deviceId?.trim().orEmpty()
        if (assignedDeviceId.isNotBlank() && assignedDeviceId != cleanCurrentDevice) {
            return LicenseValidationResult.Invalid("Esta licencia ya está vinculada a otro dispositivo.")
        }
        val resolvedDeviceId = cleanCurrentDevice.ifBlank { assignedDeviceId }

        val normalizedType = dto.tipo.trim().uppercase(Locale.ROOT).ifBlank { "MENSUAL" }
        val isLifetime = normalizedType == "DE_POR_VIDA" ||
            normalizedType == "VITALICIA" ||
            normalizedType == "LIFETIME"

        if (isLifetime) {
            return LicenseValidationResult.Valid(
                VipLicenseState(
                    isVip = true,
                    codigo = cleanCode,
                    tipo = normalizedType,
                    fechaVencimientoMillis = null,
                    linkedUserId = cleanCurrentUid,
                    linkedDeviceId = resolvedDeviceId,
                    validatedAtMillis = nowMillis
                )
            )
        }

        // Monthly or date-limited license
        val expiryMillis = parseExpiryMillis(dto.fechaVencimiento)
            ?: return LicenseValidationResult.Invalid("La licencia mensual no tiene una fecha de vencimiento válida.")
        if (expiryMillis <= nowMillis) {
            return LicenseValidationResult.Invalid(
                "Esta licencia mensual venció el ${Formatters.formatDate(expiryMillis)}."
            )
        }

        return LicenseValidationResult.Valid(
            VipLicenseState(
                isVip = true,
                codigo = cleanCode,
                tipo = "MENSUAL",
                fechaVencimientoMillis = expiryMillis,
                linkedUserId = cleanCurrentUid,
                linkedDeviceId = resolvedDeviceId,
                validatedAtMillis = nowMillis
            )
        )
    }

    fun pickBestActiveLicense(
        rows: List<RemoteLicenseDto>,
        currentUserId: String,
        nowMillis: Long = System.currentTimeMillis(),
        currentDeviceId: String = ""
    ): VipLicenseState? {
        val validLicenses = rows.mapNotNull { row ->
            (validateRow(row, currentUserId, nowMillis, currentDeviceId) as? LicenseValidationResult.Valid)?.license
        }
        if (validLicenses.isEmpty()) return null
        return validLicenses.firstOrNull { it.isLifetime }
            ?: validLicenses.maxByOrNull { it.fechaVencimientoMillis ?: 0L }
    }
}

object AdminAccessGate {
    private val MASTER_PIN = listOf("2026", "99").joinToString("")

    fun verifyPin(input: String): Boolean = input.trim() == MASTER_PIN
}

object VipPurchaseLinkHelper {
    const val DEFAULT_VIP_WHATSAPP_NUMBER = "5491154703299"
    const val DEFAULT_REQUEST_MESSAGE =
        "Hola! Quiero solicitar un código de activación para TallerFix PRO / VIP."

    fun buildTargetUrl(configuredTarget: String): String {
        val trimmed = configuredTarget.trim()
        if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return trimmed
        }
        val digitsOnly = trimmed.filter { it.isDigit() }
        val targetPhone = if (digitsOnly.length >= 8) digitsOnly else DEFAULT_VIP_WHATSAPP_NUMBER
        val encodedText = URLEncoder.encode(DEFAULT_REQUEST_MESSAGE, StandardCharsets.UTF_8.name())
        return "https://api.whatsapp.com/send?phone=$targetPhone&text=$encodedText"
    }
}

enum class AdminLicensePlanType(val apiTipo: String, val prefix: String) {
    MENSUAL(apiTipo = "MENSUAL", prefix = "TF-MES-"),
    VITALICIA(apiTipo = "VITALICIA", prefix = "TF-VIP-")
}

sealed interface AdminLicenseGenUiState {
    data object Idle : AdminLicenseGenUiState
    data object Loading : AdminLicenseGenUiState
    data class Success(
        val codigo: String,
        val planType: AdminLicensePlanType,
        val fechaVencimientoIso: String?,
        val fechaVencimientoMillis: Long?,
        val message: String
    ) : AdminLicenseGenUiState
    data class Error(val message: String) : AdminLicenseGenUiState
}

object AdminLicenseGenerator {
    private const val THIRTY_DAYS_MILLIS = 30L * 24L * 60L * 60L * 1000L

    fun generateCode(
        planType: AdminLicensePlanType,
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): String {
        val number = random.nextInt(10_000, 100_000)
        return "${planType.prefix}$number"
    }

    fun computeMonthlyExpiryMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        nowMillis + THIRTY_DAYS_MILLIS

    fun computeMonthlyExpiryIso(nowMillis: Long = System.currentTimeMillis()): String {
        val expiryMillis = computeMonthlyExpiryMillis(nowMillis)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(java.util.Date(expiryMillis))
    }

    fun buildShareMessage(
        codigo: String,
        planType: AdminLicensePlanType,
        fechaVencimientoMillis: Long?
    ): String {
        val cleanCode = codigo.trim().uppercase(Locale.ROOT)
        val planLabel = when (planType) {
            AdminLicensePlanType.VITALICIA -> "Licencia De Por Vida (Vitalicia)"
            AdminLicensePlanType.MENSUAL -> if (fechaVencimientoMillis != null) {
                "Licencia Mensual (30 días, vence el ${Formatters.formatDate(fechaVencimientoMillis)})"
            } else {
                "Licencia Mensual (30 días)"
            }
        }
        return buildString {
            appendLine("¡Hola! Aquí tienes tu código de activación para *TallerFix PRO / VIP*:")
            appendLine()
            appendLine("🔑 Código: *$cleanCode*")
            appendLine("📋 Plan: $planLabel")
            appendLine()
            appendLine("Para activarlo:")
            appendLine("1. Abre TallerFix e inicia sesión en *Mi Cuenta TallerFix*.")
            appendLine("2. Entra a *TallerFix PRO / VIP* y pega este código.")
            append("¡Listo!")
        }
    }

    fun buildWhatsAppShareUrl(
        codigo: String,
        planType: AdminLicensePlanType,
        fechaVencimientoMillis: Long?
    ): String {
        val msg = buildShareMessage(codigo, planType, fechaVencimientoMillis)
        val encoded = URLEncoder.encode(msg, StandardCharsets.UTF_8.name())
        return "https://api.whatsapp.com/send?text=$encoded"
    }
}
