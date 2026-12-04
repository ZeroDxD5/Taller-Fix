package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairOrderDao {
    @Query("SELECT * FROM repair_orders ORDER BY createdAtMillis DESC")
    fun getAllOrders(): Flow<List<RepairOrderEntity>>

    @Query("SELECT * FROM repair_orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: Long): Flow<RepairOrderEntity?>

    @Query("SELECT * FROM repair_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): RepairOrderEntity?

    @Query("SELECT orderCode FROM repair_orders")
    suspend fun getAllOrderCodes(): List<String>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: RepairOrderEntity): Long

    @Update
    suspend fun updateOrder(order: RepairOrderEntity)

    @Query("DELETE FROM repair_orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)
}
