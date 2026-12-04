package com.example.data

import com.example.model.OrderCodeGenerator
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepairOrderRepository(private val dao: RepairOrderDao) {
    val allOrders: Flow<List<RepairOrder>> =
        dao.getAllOrders().map { entities -> entities.map { it.toDomain() } }

    fun observeOrder(orderId: Long): Flow<RepairOrder?> =
        dao.observeOrderById(orderId).map { it?.toDomain() }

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
        internalPartCost: Double
    ) {
        val current = dao.getOrderById(orderId) ?: return
        dao.updateOrder(
            current.copy(
                status = newStatus,
                repairNotes = repairNotes,
                internalPartCost = internalPartCost,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteOrder(orderId: Long) {
        dao.deleteOrderById(orderId)
    }
}
