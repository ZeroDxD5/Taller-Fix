package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import com.example.model.WorkshopTag
import com.example.model.defaultReceptionCheck
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@JsonClass(generateAdapter = true)
data class BackupOrderLabelDto(
    val name: String,
    val colorOption: String = TagColorOption.BLUE.name
)

@JsonClass(generateAdapter = true)
data class BackupOrderDto(
    val orderCode: String,
    val createdAtMillis: Long,
    val clientName: String,
    val clientPhone: String,
    val deviceModel: String,
    val reportedIssue: String,
    val estimatedDeliveryMillis: Long,
    val estimatedBudget: Double,
    val internalPartCost: Double,
    val receptionCheck: Map<String, String> = emptyMap(),
    val status: String,
    val repairNotes: String = "",
    val updatedAtMillis: Long,
    val unlockPinOrPassword: String = "",
    val unlockPattern: List<Int> = emptyList(),
    val photoPaths: List<String> = emptyList(),
    val usedSparePartId: Long? = null,
    val usedSparePartName: String = "",
    val deliveredAtMillis: Long? = null,
    val labels: List<BackupOrderLabelDto> = emptyList(),
    val paymentStatus: String = PaymentStatus.PENDIENTE.name,
    val advancePaymentAmount: Double = 0.0,
    val ownershipDeclared: Boolean = true,
    val clientSignatureBase64: String = ""
)

@JsonClass(generateAdapter = true)
data class BackupSparePartDto(
    val name: String,
    val compatibleModel: String,
    val stockQuantity: Int,
    val unitCost: Double,
    val updatedAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class BackupWorkshopTagDto(
    val name: String,
    val colorOption: String = TagColorOption.BLUE.name,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupCashMovementDto(
    val type: String,
    val category: String,
    val description: String,
    val amount: Double,
    val timestampMillis: Long
)

@JsonClass(generateAdapter = true)
data class BackupPayloadDto(
    val schemaVersion: Int = 3,
    val app: String = "TallerFix",
    val exportedAtMillis: Long,
    val totalOrders: Int,
    val orders: List<BackupOrderDto>,
    val spareParts: List<BackupSparePartDto> = emptyList(),
    val workshopTags: List<BackupWorkshopTagDto> = emptyList(),
    val cashMovements: List<BackupCashMovementDto> = emptyList()
)

data class ParsedBackupData(
    val orders: List<RepairOrder>,
    val spareParts: List<SparePart>,
    val workshopTags: List<WorkshopTag> = emptyList(),
    val cashMovements: List<CashMovement> = emptyList()
)

object BackupManager {
    private val moshi: Moshi = Moshi.Builder().build()
    private val payloadAdapter = moshi.adapter(BackupPayloadDto::class.java).indent("  ")

    fun suggestedFileName(nowMillis: Long = System.currentTimeMillis()): String =
        "TallerFix_Backup_${Formatters.formatBackupTimestamp(nowMillis)}.json"

    fun serializeOrdersToJson(
        orders: List<RepairOrder>,
        spareParts: List<SparePart> = emptyList(),
        exportedAtMillis: Long = System.currentTimeMillis(),
        workshopTags: List<WorkshopTag> = emptyList(),
        cashMovements: List<CashMovement> = emptyList()
    ): String {
        val dtoOrders = orders.map { order ->
            BackupOrderDto(
                orderCode = order.orderCode,
                createdAtMillis = order.createdAtMillis,
                clientName = order.clientName,
                clientPhone = order.clientPhone,
                deviceModel = order.deviceModel,
                reportedIssue = order.reportedIssue,
                estimatedDeliveryMillis = order.estimatedDeliveryMillis,
                estimatedBudget = order.estimatedBudget,
                internalPartCost = order.internalPartCost,
                receptionCheck = CheckItemKey.entries.associate { item ->
                    item.storageKey to (order.receptionCheck[item] ?: CheckStatus.SIN_PROBAR).name
                },
                status = order.status.name,
                repairNotes = order.repairNotes,
                updatedAtMillis = order.updatedAtMillis,
                unlockPinOrPassword = order.unlockPinOrPassword,
                unlockPattern = order.unlockPattern,
                photoPaths = order.photoPaths,
                usedSparePartId = order.usedSparePartId,
                usedSparePartName = order.usedSparePartName,
                deliveredAtMillis = order.deliveredAtMillis,
                labels = order.labels.map { BackupOrderLabelDto(it.name, it.colorOption.name) },
                paymentStatus = order.paymentStatus.name,
                advancePaymentAmount = order.advancePaymentAmount,
                ownershipDeclared = order.ownershipDeclared,
                clientSignatureBase64 = order.clientSignatureBase64
            )
        }
        val dtoParts = spareParts.map { part ->
            BackupSparePartDto(
                name = part.name,
                compatibleModel = part.compatibleModel,
                stockQuantity = part.stockQuantity,
                unitCost = part.unitCost,
                updatedAtMillis = part.updatedAtMillis
            )
        }
        val dtoTags = workshopTags.map { tag ->
            BackupWorkshopTagDto(
                name = tag.name,
                colorOption = tag.colorOption.name,
                createdAtMillis = tag.createdAtMillis
            )
        }
        val dtoMovements = cashMovements.map { movement ->
            BackupCashMovementDto(
                type = movement.type.name,
                category = movement.category,
                description = movement.description,
                amount = movement.amount,
                timestampMillis = movement.timestampMillis
            )
        }
        val payload = BackupPayloadDto(
            schemaVersion = 3,
            app = "TallerFix",
            exportedAtMillis = exportedAtMillis,
            totalOrders = dtoOrders.size,
            orders = dtoOrders,
            spareParts = dtoParts,
            workshopTags = dtoTags,
            cashMovements = dtoMovements
        )
        return payloadAdapter.toJson(payload)
    }

    fun parseBackupFromJson(rawJson: String): Result<ParsedBackupData> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalArgumentException("El archivo seleccionado está vacío."))
        }
        return runCatching {
            val payload = payloadAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("El formato del respaldo JSON no es válido.")

            if (payload.app != "TallerFix" && payload.orders.isEmpty()) {
                throw IllegalArgumentException("El archivo no corresponde a un respaldo de TallerFix.")
            }

            val orders = payload.orders.map { dto ->
                require(dto.orderCode.isNotBlank()) { "Hay una orden sin código en el respaldo." }
                val checkMap = defaultReceptionCheck().toMutableMap()
                dto.receptionCheck.forEach { (keyStr, statusStr) ->
                    val item = CheckItemKey.fromStorageKey(keyStr)
                    val status = runCatching { CheckStatus.valueOf(statusStr) }.getOrNull()
                    if (item != null && status != null) {
                        checkMap[item] = status
                    }
                }
                val parsedStatus = runCatching { OrderStatus.valueOf(dto.status) }
                    .getOrDefault(OrderStatus.RECIBIDO)

                val restoredDeliveredAt = when {
                    dto.deliveredAtMillis != null -> dto.deliveredAtMillis
                    parsedStatus == OrderStatus.ENTREGADO -> dto.updatedAtMillis
                    else -> null
                }

                val parsedLabels = dto.labels.mapNotNull { labelDto ->
                    val name = labelDto.name.trim()
                    if (name.isBlank()) return@mapNotNull null
                    val color = runCatching { TagColorOption.valueOf(labelDto.colorOption) }
                        .getOrDefault(TagColorOption.BLUE)
                    OrderLabel(name = name, colorOption = color)
                }
                val parsedPayment = runCatching { PaymentStatus.valueOf(dto.paymentStatus) }
                    .getOrDefault(PaymentStatus.PENDIENTE)

                RepairOrder(
                    id = 0L,
                    orderCode = dto.orderCode.trim().uppercase(),
                    createdAtMillis = dto.createdAtMillis,
                    clientName = dto.clientName,
                    clientPhone = dto.clientPhone,
                    deviceModel = dto.deviceModel,
                    reportedIssue = dto.reportedIssue,
                    estimatedDeliveryMillis = dto.estimatedDeliveryMillis,
                    estimatedBudget = dto.estimatedBudget,
                    internalPartCost = dto.internalPartCost,
                    receptionCheck = checkMap,
                    status = parsedStatus,
                    repairNotes = dto.repairNotes,
                    updatedAtMillis = dto.updatedAtMillis,
                    unlockPinOrPassword = dto.unlockPinOrPassword,
                    unlockPattern = dto.unlockPattern.filter { it in 0..8 },
                    photoPaths = dto.photoPaths.filter { it.isNotBlank() },
                    usedSparePartId = dto.usedSparePartId,
                    usedSparePartName = dto.usedSparePartName,
                    deliveredAtMillis = restoredDeliveredAt,
                    labels = parsedLabels,
                    paymentStatus = parsedPayment,
                    advancePaymentAmount = dto.advancePaymentAmount.coerceAtLeast(0.0),
                    ownershipDeclared = dto.ownershipDeclared,
                    clientSignatureBase64 = dto.clientSignatureBase64.trim()
                )
            }

            val spareParts = payload.spareParts.map { dto ->
                SparePart(
                    id = 0L,
                    name = dto.name,
                    compatibleModel = dto.compatibleModel,
                    stockQuantity = dto.stockQuantity.coerceAtLeast(0),
                    unitCost = dto.unitCost.coerceAtLeast(0.0),
                    updatedAtMillis = dto.updatedAtMillis
                )
            }

            val tags = payload.workshopTags.mapNotNull { dto ->
                val clean = dto.name.trim()
                if (clean.isBlank()) return@mapNotNull null
                val color = runCatching { TagColorOption.valueOf(dto.colorOption) }
                    .getOrDefault(TagColorOption.BLUE)
                WorkshopTag(
                    id = 0L,
                    name = clean,
                    colorOption = color,
                    createdAtMillis = dto.createdAtMillis
                )
            }

            val cashMovements = payload.cashMovements.mapNotNull { dto ->
                val type = runCatching { CashMovementType.valueOf(dto.type) }.getOrNull()
                    ?: return@mapNotNull null
                CashMovement(
                    id = 0L,
                    type = type,
                    category = dto.category,
                    description = dto.description,
                    amount = dto.amount.coerceAtLeast(0.0),
                    timestampMillis = dto.timestampMillis
                )
            }

            ParsedBackupData(
                orders = orders,
                spareParts = spareParts,
                workshopTags = tags,
                cashMovements = cashMovements
            )
        }
    }

    suspend fun writeBackupToUri(
        context: Context,
        uri: Uri,
        orders: List<RepairOrder>,
        spareParts: List<SparePart> = emptyList(),
        workshopTags: List<WorkshopTag> = emptyList(),
        cashMovements: List<CashMovement> = emptyList()
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val json = serializeOrdersToJson(
                orders = orders,
                spareParts = spareParts,
                workshopTags = workshopTags,
                cashMovements = cashMovements
            )
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo de destino para escritura.")
            outputStream.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
            orders.size
        }
    }

    suspend fun readBackupFromUri(
        context: Context,
        uri: Uri
    ): Result<ParsedBackupData> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("No se pudo leer el archivo seleccionado.")
            val rawJson = inputStream.use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
            }
            parseBackupFromJson(rawJson).getOrThrow()
        }
    }

    fun shareBackupUri(context: Context, uri: Uri): Result<Unit> {
        return runCatching {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Respaldo TallerFix")
                putExtra(Intent.EXTRA_TEXT, "Respaldo de historial de reparaciones de TallerFix (.json).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Compartir respaldo JSON").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
