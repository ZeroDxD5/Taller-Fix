package com.example.sync

import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderLabel
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.TagColorOption
import com.example.model.TarifarioItem
import com.example.model.defaultReceptionCheck
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.util.Locale
import kotlin.math.roundToLong

object CloudSyncDefaults {
    const val DEFAULT_SUPABASE_URL = "https://cbhvchqjtqrlmvbcfbmh.supabase.co"
    const val DEFAULT_TALLER_ID = "mi_taller"
    const val TABLE_ORDENES = "ordenes"
    const val TABLE_REPUESTOS = "repuestos"
    const val TABLE_CAJA_MOVIMIENTOS = "caja_movimientos"
    const val TABLE_LICENCIAS = "licencias"
    const val TABLE_REPORTES_PROBLEMAS = "reportes_problemas"
    const val TABLE_PRUEBAS_VIP = "pruebas_vip"
    const val TABLE_TARIFARIO = "tarifario"
}

data class CloudSyncConfig(
    val supabaseUrl: String = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
    val supabaseAnonKey: String = "",
    val tallerId: String = CloudSyncDefaults.DEFAULT_TALLER_ID,
    val lastSyncMillis: Long = 0L,
    val lastSyncMessage: String = "",
    val vipPurchaseUrl: String = ""
) {
    val normalizedUrl: String
        get() = supabaseUrl.trim().trimEnd('/')

    val normalizedKey: String
        get() = supabaseAnonKey.trim()

    val normalizedTallerId: String
        get() = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }

    val hasValidKey: Boolean
        get() = normalizedKey.isNotBlank() &&
            (normalizedUrl.startsWith("https://") || normalizedUrl.startsWith("http://"))
}

sealed interface CloudSyncUiState {
    data object Idle : CloudSyncUiState
    data object Syncing : CloudSyncUiState
    data class Success(val message: String, val syncedAtMillis: Long) : CloudSyncUiState
    data class Error(val message: String) : CloudSyncUiState
}

@JsonClass(generateAdapter = true)
data class RemoteOrderLabelDto(
    val name: String = "",
    val colorOption: String = TagColorOption.BLUE.name
)

@JsonClass(generateAdapter = true)
data class RemoteOrderDto(
    val id: String = "",
    @Json(name = "taller_id") val tallerId: String = "",
    @Json(name = "order_code") val orderCode: String = "",
    @Json(name = "created_at_millis") val createdAtMillis: Long = 0L,
    @Json(name = "updated_at_millis") val updatedAtMillis: Long = 0L,
    @Json(name = "delivered_at_millis") val deliveredAtMillis: Long? = null,
    @Json(name = "client_name") val clientName: String = "",
    @Json(name = "client_phone") val clientPhone: String = "",
    @Json(name = "device_model") val deviceModel: String = "",
    @Json(name = "reported_issue") val reportedIssue: String = "",
    @Json(name = "estimated_delivery_millis") val estimatedDeliveryMillis: Long = 0L,
    @Json(name = "estimated_budget") val estimatedBudget: Double = 0.0,
    @Json(name = "internal_part_cost") val internalPartCost: Double = 0.0,
    val status: String = OrderStatus.RECIBIDO.name,
    @Json(name = "repair_notes") val repairNotes: String = "",
    @Json(name = "unlock_pin") val unlockPin: String = "",
    @Json(name = "unlock_pattern") val unlockPattern: List<Int> = emptyList(),
    @Json(name = "reception_check") val receptionCheck: Map<String, String> = emptyMap(),
    @Json(name = "used_spare_part_name") val usedSparePartName: String = "",
    val labels: List<RemoteOrderLabelDto> = emptyList(),
    @Json(name = "payment_status") val paymentStatus: String = PaymentStatus.PENDIENTE.name,
    @Json(name = "advance_payment_amount") val advancePaymentAmount: Double = 0.0,
    val eliminado: Boolean = false,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "firma_base64") val firmaBase64: String = ""
)

@JsonClass(generateAdapter = true)
data class RemoteProblemReportInsertDto(
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "email_usuario") val emailUsuario: String = "",
    @Json(name = "version_app") val versionApp: String = "",
    val dispositivo: String = "",
    val categoria: String = "",
    val mensaje: String = ""
)

@JsonClass(generateAdapter = true)
data class RemoteProblemReportDto(
    val id: String? = null,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "email_usuario") val emailUsuario: String? = null,
    @Json(name = "version_app") val versionApp: String? = null,
    val dispositivo: String? = null,
    val categoria: String? = null,
    val mensaje: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
)

sealed interface ReportSubmitUiState {
    data object Idle : ReportSubmitUiState
    data object Loading : ReportSubmitUiState
    data class Success(
        val message: String,
        val category: String,
        val submittedText: String
    ) : ReportSubmitUiState
    data class Error(
        val message: String,
        val category: String,
        val attemptedText: String
    ) : ReportSubmitUiState
}

sealed interface AdminReportsUiState {
    data object Idle : AdminReportsUiState
    data object Loading : AdminReportsUiState
    data class Success(val reports: List<RemoteProblemReportDto>) : AdminReportsUiState
    data class Error(val message: String) : AdminReportsUiState
}

@JsonClass(generateAdapter = true)
data class RemoteSparePartDto(
    val id: String = "",
    @Json(name = "taller_id") val tallerId: String = "",
    val nombre: String = "",
    @Json(name = "modelo_compatible") val modeloCompatible: String = "",
    val stock: Int = 0,
    @Json(name = "costo_unitario") val costoUnitario: Double = 0.0,
    @Json(name = "updated_at_millis") val updatedAtMillis: Long = 0L,
    val eliminado: Boolean = false,
    @Json(name = "user_id") val userId: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteCashMovementDto(
    val id: String = "",
    @Json(name = "taller_id") val tallerId: String = "",
    val tipo: String = CashMovementType.INGRESO_EXTRA.name,
    val categoria: String = "",
    val descripcion: String = "",
    val monto: Double = 0.0,
    @Json(name = "timestamp_millis") val timestampMillis: Long = 0L,
    @Json(name = "updated_at_millis") val updatedAtMillis: Long = 0L,
    val eliminado: Boolean = false,
    @Json(name = "user_id") val userId: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteTarifarioDto(
    val id: String = "",
    @Json(name = "taller_id") val tallerId: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val precio: Double = 0.0,
    @Json(name = "updated_at_millis") val updatedAtMillis: Long = 0L,
    val eliminado: Boolean = false,
    @Json(name = "user_id") val userId: String? = null
)

data class PendingSyncQueue(
    val orders: Map<String, RemoteOrderDto> = emptyMap(),
    val spareParts: Map<String, RemoteSparePartDto> = emptyMap(),
    val cashMovements: Map<String, RemoteCashMovementDto> = emptyMap(),
    val tarifario: Map<String, RemoteTarifarioDto> = emptyMap()
) {
    val isEmpty: Boolean
        get() = orders.isEmpty() && spareParts.isEmpty() && cashMovements.isEmpty() && tarifario.isEmpty()
}

object SyncKeyHelper {
    private fun slug(raw: String): String =
        raw.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("""\s+"""), " ")

    fun orderSyncId(tallerId: String, orderCode: String): String =
        "${tallerId.trim()}__${orderCode.trim().uppercase(Locale.ROOT)}"

    fun sparePartKey(name: String, compatibleModel: String): String =
        "${slug(name)}|${slug(compatibleModel)}"

    fun sparePartSyncId(tallerId: String, name: String, compatibleModel: String): String =
        "${tallerId.trim()}__${slug(name)}__${slug(compatibleModel)}"

    fun tarifarioKey(name: String, category: String): String =
        "${slug(name)}|${slug(category)}"

    fun tarifarioSyncId(tallerId: String, name: String, category: String): String =
        "${tallerId.trim()}__${slug(name)}__${slug(category)}"

    fun cashMovementKey(type: CashMovementType, timestampMillis: Long, amount: Double, description: String): String {
        val cents = (amount * 100.0).roundToLong()
        return "${type.name}|$timestampMillis|$cents|${slug(description)}"
    }

    fun cashMovementSyncId(
        tallerId: String,
        type: CashMovementType,
        timestampMillis: Long,
        amount: Double,
        description: String
    ): String {
        val cents = (amount * 100.0).roundToLong()
        return "${tallerId.trim()}__${type.name}__${timestampMillis}__${cents}__${slug(description)}"
    }
}

fun RepairOrder.toRemoteDto(
    tallerId: String,
    eliminado: Boolean = false,
    overrideUpdatedAt: Long? = null,
    userId: String? = null
): RemoteOrderDto {
    val cleanCode = orderCode.trim().uppercase(Locale.ROOT)
    val cleanTaller = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
    return RemoteOrderDto(
        id = SyncKeyHelper.orderSyncId(cleanTaller, cleanCode),
        tallerId = cleanTaller,
        orderCode = cleanCode,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = overrideUpdatedAt ?: updatedAtMillis,
        deliveredAtMillis = deliveredAtMillis,
        clientName = clientName,
        clientPhone = clientPhone,
        deviceModel = deviceModel,
        reportedIssue = reportedIssue,
        estimatedDeliveryMillis = estimatedDeliveryMillis,
        estimatedBudget = estimatedBudget,
        internalPartCost = internalPartCost,
        status = status.name,
        repairNotes = repairNotes,
        unlockPin = unlockPinOrPassword,
        unlockPattern = unlockPattern,
        receptionCheck = CheckItemKey.entries.associate { key ->
            key.storageKey to (receptionCheck[key] ?: CheckStatus.SIN_PROBAR).name
        },
        usedSparePartName = usedSparePartName,
        labels = labels.map { RemoteOrderLabelDto(name = it.name, colorOption = it.colorOption.name) },
        paymentStatus = paymentStatus.name,
        advancePaymentAmount = advancePaymentAmount,
        eliminado = eliminado,
        userId = userId?.trim()?.ifBlank { null },
        firmaBase64 = clientSignatureBase64
    )
}

fun RemoteOrderDto.toDomain(existingLocalId: Long = 0L): RepairOrder {
    val parsedStatus = runCatching { OrderStatus.valueOf(status.trim()) }.getOrDefault(OrderStatus.RECIBIDO)
    val parsedPay = runCatching { PaymentStatus.valueOf(paymentStatus.trim()) }.getOrDefault(PaymentStatus.PENDIENTE)
    val parsedCheck = defaultReceptionCheck().toMutableMap()
    receptionCheck.forEach { (k, v) ->
        val key = CheckItemKey.fromStorageKey(k)
        val statusVal = runCatching { CheckStatus.valueOf(v.trim()) }.getOrNull()
        if (key != null && statusVal != null) {
            parsedCheck[key] = statusVal
        }
    }
    val parsedLabels = labels.mapNotNull { dto ->
        val cleanName = dto.name.trim()
        if (cleanName.isBlank()) return@mapNotNull null
        val color = runCatching { TagColorOption.valueOf(dto.colorOption.trim()) }.getOrDefault(TagColorOption.BLUE)
        OrderLabel(name = cleanName, colorOption = color)
    }
    val resolvedCode = orderCode.trim().uppercase(Locale.ROOT)
        .ifBlank { id.substringAfter("__").trim().uppercase(Locale.ROOT) }
    val resolvedUpdated = if (updatedAtMillis > 0L) updatedAtMillis else System.currentTimeMillis()
    val resolvedCreated = if (createdAtMillis > 0L) createdAtMillis else resolvedUpdated
    val resolvedDelivered = when {
        deliveredAtMillis != null -> deliveredAtMillis
        parsedStatus == OrderStatus.ENTREGADO -> resolvedUpdated
        else -> null
    }
    return RepairOrder(
        id = existingLocalId,
        orderCode = resolvedCode,
        createdAtMillis = resolvedCreated,
        clientName = clientName,
        clientPhone = clientPhone,
        deviceModel = deviceModel,
        reportedIssue = reportedIssue,
        estimatedDeliveryMillis = if (estimatedDeliveryMillis > 0L) estimatedDeliveryMillis else resolvedCreated + 86_400_000L,
        estimatedBudget = estimatedBudget.coerceAtLeast(0.0),
        internalPartCost = internalPartCost.coerceAtLeast(0.0),
        receptionCheck = parsedCheck,
        status = parsedStatus,
        repairNotes = repairNotes,
        updatedAtMillis = resolvedUpdated,
        unlockPinOrPassword = unlockPin,
        unlockPattern = unlockPattern.filter { it in 0..8 },
        photoPaths = emptyList(),
        usedSparePartId = null,
        usedSparePartName = usedSparePartName,
        deliveredAtMillis = resolvedDelivered,
        labels = parsedLabels,
        paymentStatus = parsedPay,
        advancePaymentAmount = advancePaymentAmount.coerceAtLeast(0.0),
        clientSignatureBase64 = firmaBase64.trim()
    )
}

fun SparePart.toRemoteDto(
    tallerId: String,
    eliminado: Boolean = false,
    overrideUpdatedAt: Long? = null,
    userId: String? = null
): RemoteSparePartDto {
    val cleanTaller = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
    return RemoteSparePartDto(
        id = SyncKeyHelper.sparePartSyncId(cleanTaller, name, compatibleModel),
        tallerId = cleanTaller,
        nombre = name.trim(),
        modeloCompatible = compatibleModel.trim(),
        stock = stockQuantity.coerceAtLeast(0),
        costoUnitario = unitCost.coerceAtLeast(0.0),
        updatedAtMillis = overrideUpdatedAt ?: updatedAtMillis,
        eliminado = eliminado,
        userId = userId?.trim()?.ifBlank { null }
    )
}

fun RemoteSparePartDto.toDomain(existingLocalId: Long = 0L): SparePart = SparePart(
    id = existingLocalId,
    name = nombre.trim(),
    compatibleModel = modeloCompatible.trim(),
    stockQuantity = stock.coerceAtLeast(0),
    unitCost = costoUnitario.coerceAtLeast(0.0),
    updatedAtMillis = if (updatedAtMillis > 0L) updatedAtMillis else System.currentTimeMillis()
)

fun CashMovement.toRemoteDto(
    tallerId: String,
    eliminado: Boolean = false,
    overrideUpdatedAt: Long? = null,
    userId: String? = null
): RemoteCashMovementDto {
    val cleanTaller = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
    return RemoteCashMovementDto(
        id = SyncKeyHelper.cashMovementSyncId(cleanTaller, type, timestampMillis, amount, description),
        tallerId = cleanTaller,
        tipo = type.name,
        categoria = category.trim(),
        descripcion = description.trim(),
        monto = amount.coerceAtLeast(0.0),
        timestampMillis = timestampMillis,
        updatedAtMillis = overrideUpdatedAt ?: timestampMillis,
        eliminado = eliminado,
        userId = userId?.trim()?.ifBlank { null }
    )
}

fun RemoteCashMovementDto.toDomain(existingLocalId: Long = 0L): CashMovement {
    val parsedType = runCatching { CashMovementType.valueOf(tipo.trim()) }.getOrDefault(CashMovementType.INGRESO_EXTRA)
    return CashMovement(
        id = existingLocalId,
        type = parsedType,
        category = categoria.trim().ifBlank { "General" },
        description = descripcion.trim(),
        amount = monto.coerceAtLeast(0.0),
        timestampMillis = if (timestampMillis > 0L) timestampMillis else System.currentTimeMillis()
    )
}

fun TarifarioItem.toRemoteDto(
    tallerId: String,
    eliminado: Boolean = false,
    overrideUpdatedAt: Long? = null,
    userId: String? = null
): RemoteTarifarioDto {
    val cleanTaller = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
    return RemoteTarifarioDto(
        id = SyncKeyHelper.tarifarioSyncId(cleanTaller, name, category),
        tallerId = cleanTaller,
        nombre = name.trim(),
        categoria = category.trim().ifBlank { "General" },
        precio = price.coerceAtLeast(0.0),
        updatedAtMillis = overrideUpdatedAt ?: updatedAtMillis,
        eliminado = eliminado,
        userId = userId?.trim()?.ifBlank { null }
    )
}

fun RemoteTarifarioDto.toDomain(existingLocalId: Long = 0L): TarifarioItem = TarifarioItem(
    id = existingLocalId,
    name = nombre.trim(),
    category = categoria.trim().ifBlank { "General" },
    price = precio.coerceAtLeast(0.0),
    updatedAtMillis = if (updatedAtMillis > 0L) updatedAtMillis else System.currentTimeMillis()
)
