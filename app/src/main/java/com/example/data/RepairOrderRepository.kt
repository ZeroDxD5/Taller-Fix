package com.example.data

import com.example.model.OrderCodeGenerator
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class RestoreMode {
    MERGE_SKIP_DUPLICATES,
    REPLACE_ALL
}

data class RestoreSummary(
    val importedCount: Int,
    val skippedDuplicatesCount: Int,
    val mode: RestoreMode
)

class RepairOrderRepository(private val dao: RepairOrderDao) {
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
        return dao.insertOrder(order.toEntity())
    }

    suspend fun updateTechnicalDetails(
        orderId: Long,
        newStatus: OrderStatus,
        repairNotes: String,
        estimatedBudget: Double,
        internalPartCost: Double
    ) {
        val current = dao.getOrderById(orderId) ?: return
        dao.updateOrder(
            current.copy(
                status = newStatus,
                repairNotes = repairNotes,
                estimatedBudget = estimatedBudget,
                internalPartCost = internalPartCost,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun restoreOrders(orders: List<RepairOrder>, mode: RestoreMode): RestoreSummary {
        val normalizedEntities = orders
            .distinctBy { it.orderCode.trim().uppercase() }
            .map { it.copy(id = 0L, orderCode = it.orderCode.trim().uppercase()).toEntity() }

        return when (mode) {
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
                    mode = mode
                )
            }

            RestoreMode.REPLACE_ALL -> {
                dao.replaceAllOrders(normalizedEntities)
                RestoreSummary(
                    importedCount = normalizedEntities.size,
                    skippedDuplicatesCount = (orders.size - normalizedEntities.size).coerceAtLeast(0),
                    mode = mode
                )
            }
        }
    }

    suspend fun deleteOrder(orderId: Long) {
        dao.deleteOrderById(orderId)
    }
}
