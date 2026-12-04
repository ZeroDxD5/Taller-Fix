package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SparePartDao {
    @Query("SELECT * FROM spare_parts ORDER BY stockQuantity ASC, name ASC")
    fun getAllSpareParts(): Flow<List<SparePartEntity>>

    @Query("SELECT * FROM spare_parts ORDER BY name ASC")
    suspend fun getAllSparePartsSnapshot(): List<SparePartEntity>

    @Query("SELECT * FROM spare_parts WHERE id = :partId LIMIT 1")
    suspend fun getById(partId: Long): SparePartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSparePart(part: SparePartEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpareParts(parts: List<SparePartEntity>)

    @Update
    suspend fun updateSparePart(part: SparePartEntity)

    @Query(
        "UPDATE spare_parts SET stockQuantity = stockQuantity - 1, updatedAtMillis = :updatedAtMillis WHERE id = :partId AND stockQuantity > 0"
    )
    suspend fun decrementStockIfAvailable(partId: Long, updatedAtMillis: Long): Int

    @Query(
        "UPDATE spare_parts SET stockQuantity = MAX(0, stockQuantity + :delta), updatedAtMillis = :updatedAtMillis WHERE id = :partId"
    )
    suspend fun adjustStock(partId: Long, delta: Int, updatedAtMillis: Long)

    @Query("DELETE FROM spare_parts WHERE id = :partId")
    suspend fun deleteById(partId: Long)

    @Query("DELETE FROM spare_parts")
    suspend fun deleteAll()
}
