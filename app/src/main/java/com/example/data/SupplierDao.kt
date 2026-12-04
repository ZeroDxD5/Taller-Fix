package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    @Query("SELECT * FROM supplier_providers ORDER BY isDefault DESC, createdAtMillis ASC, id ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM supplier_providers ORDER BY isDefault DESC, createdAtMillis ASC, id ASC")
    suspend fun getAllSuppliersSnapshot(): List<SupplierEntity>

    @Query("SELECT COUNT(*) FROM supplier_providers")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSuppliers(suppliers: List<SupplierEntity>)

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Query("UPDATE supplier_providers SET isEnabled = :isEnabled WHERE id = :supplierId")
    suspend fun setSupplierEnabled(supplierId: Long, isEnabled: Boolean)

    @Query("DELETE FROM supplier_providers WHERE id = :supplierId")
    suspend fun deleteById(supplierId: Long)
}
