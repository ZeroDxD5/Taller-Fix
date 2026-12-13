package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.CashMovementType
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderLabel
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.TagColorOption
import com.example.model.defaultReceptionCheck

@Entity(
    tableName = "repair_orders",
    indices = [Index(value = ["orderCode"], unique = true)]
)
data class RepairOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderCode: String,
    val createdAtMillis: Long,
    val clientName: String,
    val clientPhone: String,
    val deviceModel: String,
    val reportedIssue: String,
    val estimatedDeliveryMillis: Long,
    val estimatedBudget: Double,
    val internalPartCost: Double,
    val receptionCheckSerialized: String,
    val status: OrderStatus,
    val repairNotes: String,
    val updatedAtMillis: Long,
    val unlockPinOrPassword: String = "",
    val unlockPatternSerialized: String = "",
    val photoPathsSerialized: String = "",
    val usedSparePartId: Long? = null,
    val usedSparePartName: String = "",
    val deliveredAtMillis: Long? = null,
    val labelsSerialized: String = "",
    val paymentStatus: PaymentStatus = PaymentStatus.PENDIENTE,
    val advancePaymentAmount: Double = 0.0,
    val ownershipDeclared: Boolean = true,
    val clientSignatureBase64: String = ""
)

class RepairOrderConverters {
    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(raw: String): OrderStatus =
        runCatching { OrderStatus.valueOf(raw) }.getOrDefault(OrderStatus.RECIBIDO)

    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String = status.name

    @TypeConverter
    fun toPaymentStatus(raw: String): PaymentStatus =
        runCatching { PaymentStatus.valueOf(raw) }.getOrDefault(PaymentStatus.PENDIENTE)

    @TypeConverter
    fun fromTagColorOption(option: TagColorOption): String = option.name

    @TypeConverter
    fun toTagColorOption(raw: String): TagColorOption =
        runCatching { TagColorOption.valueOf(raw) }.getOrDefault(TagColorOption.BLUE)

    @TypeConverter
    fun fromCashMovementType(type: CashMovementType): String = type.name

    @TypeConverter
    fun toCashMovementType(raw: String): CashMovementType =
        runCatching { CashMovementType.valueOf(raw) }.getOrDefault(CashMovementType.INGRESO_EXTRA)
}

object OrderLabelsSerializer {
    private fun escape(text: String): String =
        text.trim()
            .replace("%", "%25")
            .replace("|", "%7C")
            .replace(":", "%3A")

    private fun unescape(text: String): String =
        text.replace("%3A", ":")
            .replace("%7C", "|")
            .replace("%25", "%")

    fun serialize(labels: List<OrderLabel>): String =
        labels.filter { it.name.isNotBlank() }
            .distinctBy { it.name.trim().lowercase() }
            .joinToString(separator = "|") { label ->
                "${escape(label.name)}:${label.colorOption.name}"
            }

    fun deserialize(raw: String): List<OrderLabel> {
        if (raw.isBlank()) return emptyList()
        return raw.split("|")
            .mapNotNull { entry ->
                val parts = entry.split(":", limit = 2)
                if (parts.isEmpty()) return@mapNotNull null
                val name = unescape(parts[0]).trim()
                if (name.isBlank()) return@mapNotNull null
                val color = parts.getOrNull(1)?.let { colorStr ->
                    runCatching { TagColorOption.valueOf(colorStr.trim()) }.getOrNull()
                } ?: TagColorOption.BLUE
                OrderLabel(name = name, colorOption = color)
            }
            .distinctBy { it.name.lowercase() }
    }
}

object ReceptionCheckSerializer {
    fun serialize(map: Map<CheckItemKey, CheckStatus>): String =
        CheckItemKey.entries.joinToString(separator = ";") { key ->
            val value = map[key] ?: CheckStatus.SIN_PROBAR
            "${key.storageKey}=${value.name}"
        }

    fun deserialize(raw: String): Map<CheckItemKey, CheckStatus> {
        if (raw.isBlank()) return defaultReceptionCheck()
        val parsed = defaultReceptionCheck().toMutableMap()
        raw.split(";").forEach { pair ->
            val parts = pair.split("=", limit = 2)
            if (parts.size == 2) {
                val key = CheckItemKey.fromStorageKey(parts[0])
                val status = runCatching { CheckStatus.valueOf(parts[1]) }.getOrNull()
                if (key != null && status != null) {
                    parsed[key] = status
                }
            }
        }
        return parsed
    }
}

object PatternAndPhotoSerializer {
    fun serializePattern(pattern: List<Int>): String =
        pattern.filter { it in 0..8 }.joinToString(separator = ",")

    fun deserializePattern(raw: String): List<Int> {
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..8 }
    }

    fun serializePaths(paths: List<String>): String =
        paths.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(separator = "|")

    fun deserializePaths(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }
}

fun RepairOrderEntity.toDomain(): RepairOrder = RepairOrder(
    id = id,
    orderCode = orderCode,
    createdAtMillis = createdAtMillis,
    clientName = clientName,
    clientPhone = clientPhone,
    deviceModel = deviceModel,
    reportedIssue = reportedIssue,
    estimatedDeliveryMillis = estimatedDeliveryMillis,
    estimatedBudget = estimatedBudget,
    internalPartCost = internalPartCost,
    receptionCheck = ReceptionCheckSerializer.deserialize(receptionCheckSerialized),
    status = status,
    repairNotes = repairNotes,
    updatedAtMillis = updatedAtMillis,
    unlockPinOrPassword = unlockPinOrPassword,
    unlockPattern = PatternAndPhotoSerializer.deserializePattern(unlockPatternSerialized),
    photoPaths = PatternAndPhotoSerializer.deserializePaths(photoPathsSerialized),
    usedSparePartId = usedSparePartId,
    usedSparePartName = usedSparePartName,
    deliveredAtMillis = deliveredAtMillis,
    labels = OrderLabelsSerializer.deserialize(labelsSerialized),
    paymentStatus = paymentStatus,
    advancePaymentAmount = advancePaymentAmount,
    ownershipDeclared = ownershipDeclared,
    clientSignatureBase64 = clientSignatureBase64
)

fun RepairOrder.toEntity(): RepairOrderEntity = RepairOrderEntity(
    id = id,
    orderCode = orderCode,
    createdAtMillis = createdAtMillis,
    clientName = clientName,
    clientPhone = clientPhone,
    deviceModel = deviceModel,
    reportedIssue = reportedIssue,
    estimatedDeliveryMillis = estimatedDeliveryMillis,
    estimatedBudget = estimatedBudget,
    internalPartCost = internalPartCost,
    receptionCheckSerialized = ReceptionCheckSerializer.serialize(receptionCheck),
    status = status,
    repairNotes = repairNotes,
    updatedAtMillis = updatedAtMillis,
    unlockPinOrPassword = unlockPinOrPassword,
    unlockPatternSerialized = PatternAndPhotoSerializer.serializePattern(unlockPattern),
    photoPathsSerialized = PatternAndPhotoSerializer.serializePaths(photoPaths),
    usedSparePartId = usedSparePartId,
    usedSparePartName = usedSparePartName,
    deliveredAtMillis = deliveredAtMillis,
    labelsSerialized = OrderLabelsSerializer.serialize(labels),
    paymentStatus = paymentStatus,
    advancePaymentAmount = advancePaymentAmount,
    ownershipDeclared = ownershipDeclared,
    clientSignatureBase64 = clientSignatureBase64
)
