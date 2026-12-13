package com.example.data

import androidx.room.withTransaction
import com.example.model.OrderCodeGenerator
import com.example.model.OrderLabel
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class RestoreMode {
    MERGE_SKIP_DUPLICATES,
    REPLACE_ALL
}

data class RestoreSummary(
    val importedCount: Int,
    val skippedDuplicatesCount: Int,
    val importedSparePartsCount: Int,
    val mode: RestoreMode
)

class RepairOrderRepository(
    private val dao: RepairOrderDao,
    private val sparePartDao: SparePartDao? = null,
    private val database: TallerFixDatabase? = null,
    private val onOrdersChanged: (() -> Unit)? = null
) {
    val allOrders: Flow<List<RepairOrder>> =
        dao.getAllOrders().map { entities -> entities.map { it.toDomain() } }

    fun observeOrder(orderId: Long): Flow<RepairOrder?> =
        dao.observeOrderById(orderId).map { it?.toDomain() }

    suspend fun getAllOrdersSnapshot(): List<RepairOrder> =
        dao.getAllOrdersSnapshot().map { it.toDomain() }

    suspend fun generateUniqueOrderCode(): String {
        val existing = dao.getAllOrderCodes().toSet()
        return OrderCodeGenerator.generate(existing)
    }

    suspend fun createOrder(order: RepairOrder): Long {
        val block: suspend () -> Long = {
            val insertedId = dao.insertOrder(order.toEntity())
            val partId = order.usedSparePartId
            if (partId != null && sparePartDao != null) {
                sparePartDao.decrementStockIfAvailable(partId, System.currentTimeMillis())
            }
            insertedId
        }
        val newId = if (database != null) {
            database.withTransaction { block() }
        } else {
            block()
        }
        onOrdersChanged?.invoke()
        return newId
    }

    suspend fun updateTechnicalDetails(
        orderId: Long,
        newStatus: OrderStatus,
        repairNotes: String,
        estimatedBudget: Double,
        internalPartCost: Double,
        newlySelectedSparePartId: Long? = null,
        newlySelectedSparePartName: String? = null,
        labels: List<OrderLabel>? = null,
        paymentStatus: PaymentStatus? = null,
        advancePaymentAmount: Double? = null
    ) {
        val block: suspend () -> Unit = {
            val current = dao.getOrderById(orderId)
            if (current != null) {
                var finalPartId = current.usedSparePartId
                var finalPartName = current.usedSparePartName

                if (newlySelectedSparePartId != null &&
                    newlySelectedSparePartId != current.usedSparePartId
                ) {
                    sparePartDao?.decrementStockIfAvailable(
                        newlySelectedSparePartId,
                        System.currentTimeMillis()
                    )
                    finalPartId = newlySelectedSparePartId
                    finalPartName = newlySelectedSparePartName.orEmpty()
                } else if (newlySelectedSparePartId == null && newlySelectedSparePartName == "") {
                    finalPartId = null
                    finalPartName = ""
                }

                val nowMillis = System.currentTimeMillis()
                val updatedDeliveredAt = when {
                    newStatus == OrderStatus.ENTREGADO ->
                        current.deliveredAtMillis ?: nowMillis
                    else -> null
                }

                val finalPaymentStatus = paymentStatus ?: current.paymentStatus
                val finalAdvance = when (finalPaymentStatus) {
                    PaymentStatus.PENDIENTE -> 0.0
                    PaymentStatus.SENADO -> (advancePaymentAmount ?: current.advancePaymentAmount).coerceAtLeast(0.0)
                    PaymentStatus.PAGADO_TOTAL -> estimatedBudget.coerceAtLeast(0.0)
                }

                dao.updateOrder(
                    current.copy(
                        status = newStatus,
                        repairNotes = repairNotes,
                        estimatedBudget = estimatedBudget,
                        internalPartCost = internalPartCost,
                        usedSparePartId = finalPartId,
                        usedSparePartName = finalPartName,
                        updatedAtMillis = nowMillis,
                        deliveredAtMillis = updatedDeliveredAt,
                        labelsSerialized = labels?.let { OrderLabelsSerializer.serialize(it) }
                            ?: current.labelsSerialized,
                        paymentStatus = finalPaymentStatus,
                        advancePaymentAmount = finalAdvance
                    )
                )
            }
        }
        if (database != null) {
            database.withTransaction { block() }
        } else {
            block()
        }
        onOrdersChanged?.invoke()
    }

    suspend fun updateOrderLabels(orderId: Long, labels: List<OrderLabel>) {
        val current = dao.getOrderById(orderId) ?: return
        dao.updateOrder(
            current.copy(
                labelsSerialized = OrderLabelsSerializer.serialize(labels),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        onOrdersChanged?.invoke()
    }

    suspend fun updatePaymentDetails(
        orderId: Long,
        paymentStatus: PaymentStatus,
        advancePaymentAmount: Double
    ) {
        val current = dao.getOrderById(orderId) ?: return
        val normalizedAdvance = when (paymentStatus) {
            PaymentStatus.PENDIENTE -> 0.0
            PaymentStatus.SENADO -> advancePaymentAmount.coerceIn(0.0, current.estimatedBudget.coerceAtLeast(0.0))
            PaymentStatus.PAGADO_TOTAL -> current.estimatedBudget.coerceAtLeast(0.0)
        }
        dao.updateOrder(
            current.copy(
                paymentStatus = paymentStatus,
                advancePaymentAmount = normalizedAdvance,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        onOrdersChanged?.invoke()
    }

    suspend fun updateClientSignature(orderId: Long, signatureBase64: String) {
        val current = dao.getOrderById(orderId) ?: return
        dao.updateOrder(
            current.copy(
                clientSignatureBase64 = signatureBase64.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        onOrdersChanged?.invoke()
    }

    suspend fun restoreOrders(
        orders: List<RepairOrder>,
        spareParts: List<SparePart>,
        mode: RestoreMode
    ): RestoreSummary {
        val normalizedEntities = orders
            .distinctBy { it.orderCode.trim().uppercase() }
            .map { it.copy(id = 0L, orderCode = it.orderCode.trim().uppercase()).toEntity() }

        val block: suspend () -> RestoreSummary = {
            var importedParts = 0
            if (sparePartDao != null && spareParts.isNotEmpty()) {
                when (mode) {
                    RestoreMode.REPLACE_ALL -> {
                        sparePartDao.deleteAll()
                        sparePartDao.insertSpareParts(spareParts.map { it.copy(id = 0L).toEntity() })
                        importedParts = spareParts.size
                    }
                    RestoreMode.MERGE_SKIP_DUPLICATES -> {
                        val existingKeys = sparePartDao.getAllSparePartsSnapshot()
                            .map { "${it.name.trim().lowercase()}|${it.compatibleModel.trim().lowercase()}" }
                            .toSet()
                        val newParts = spareParts.filter {
                            "${it.name.trim().lowercase()}|${it.compatibleModel.trim().lowercase()}" !in existingKeys
                        }
                        if (newParts.isNotEmpty()) {
                            sparePartDao.insertSpareParts(newParts.map { it.copy(id = 0L).toEntity() })
                        }
                        importedParts = newParts.size
                    }
                }
            }

            when (mode) {
                RestoreMode.MERGE_SKIP_DUPLICATES -> {
                    val existingCodes = dao.getAllOrderCodes().map { it.trim().uppercase() }.toSet()
                    val toInsert = normalizedEntities.filter { it.orderCode !in existingCodes }
                    val insertedIds = if (toInsert.isNotEmpty()) {
                        dao.insertOrdersIgnore(toInsert)
                    } else {
                        emptyList()
                    }
                    val importedCount = insertedIds.count { it > 0L }
                    val skippedCount = orders.size - importedCount
                    RestoreSummary(
                        importedCount = importedCount,
                        skippedDuplicatesCount = skippedCount.coerceAtLeast(0),
                        importedSparePartsCount = importedParts,
                        mode = mode
                    )
                }

                RestoreMode.REPLACE_ALL -> {
                    dao.replaceAllOrders(normalizedEntities)
                    RestoreSummary(
                        importedCount = normalizedEntities.size,
                        skippedDuplicatesCount = (orders.size - normalizedEntities.size).coerceAtLeast(0),
                        importedSparePartsCount = importedParts,
                        mode = mode
                    )
                }
            }
        }

        val summary = if (database != null) {
            database.withTransaction { block() }
        } else {
            block()
        }
        onOrdersChanged?.invoke()
        return summary
    }

    suspend fun getOrderSnapshot(orderId: Long): RepairOrder? =
        dao.getOrderById(orderId)?.toDomain()

    suspend fun upsertOrderFromSync(order: RepairOrder) {
        val cleanCode = order.orderCode.trim().uppercase()
        if (cleanCode.isBlank()) return
        val existing = dao.getAllOrdersSnapshot()
            .find { it.orderCode.trim().uppercase() == cleanCode }
        if (existing != null) {
            val existingPhotos = existing.toDomain().photoPaths
            val mergedSignature = order.clientSignatureBase64.ifBlank { existing.clientSignatureBase64 }
            dao.updateOrder(
                order.copy(
                    id = existing.id,
                    orderCode = cleanCode,
                    photoPaths = existingPhotos.takeIf { order.photoPaths.isEmpty() } ?: order.photoPaths,
                    usedSparePartId = existing.usedSparePartId,
                    clientSignatureBase64 = mergedSignature
                ).toEntity()
            )
        } else {
            dao.insertOrder(order.copy(id = 0L, orderCode = cleanCode).toEntity())
        }
        onOrdersChanged?.invoke()
    }

    suspend fun deleteOrderByCodeFromSync(orderCode: String) {
        val cleanCode = orderCode.trim().uppercase()
        if (cleanCode.isBlank()) return
        val existing = dao.getAllOrdersSnapshot()
            .find { it.orderCode.trim().uppercase() == cleanCode } ?: return
        dao.deleteOrderById(existing.id)
        onOrdersChanged?.invoke()
    }

    suspend fun deleteOrder(orderId: Long) {
        dao.deleteOrderById(orderId)
        onOrdersChanged?.invoke()
    }
}
