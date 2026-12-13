package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import com.example.model.DefaultTarifarioItems
import com.example.model.TarifarioCalculator
import com.example.model.TarifarioItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

@Entity(tableName = "tarifario_items")
data class TarifarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val price: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

fun TarifarioEntity.toDomain(): TarifarioItem = TarifarioItem(
    id = id,
    name = name,
    category = category,
    price = price,
    updatedAtMillis = updatedAtMillis
)

fun TarifarioItem.toEntity(): TarifarioEntity = TarifarioEntity(
    id = id,
    name = name,
    category = category,
    price = price,
    updatedAtMillis = updatedAtMillis
)

@Dao
interface TarifarioDao {
    @Query("SELECT * FROM tarifario_items ORDER BY category ASC, name ASC")
    fun observeAll(): Flow<List<TarifarioEntity>>

    @Query("SELECT * FROM tarifario_items ORDER BY category ASC, name ASC")
    suspend fun getAllSnapshot(): List<TarifarioEntity>

    @Query("SELECT * FROM tarifario_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TarifarioEntity?

    @Query("SELECT COUNT(*) FROM tarifario_items")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TarifarioEntity): Long

    @Update
    suspend fun update(entity: TarifarioEntity)

    @Query("DELETE FROM tarifario_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

class TarifarioRepository(private val dao: TarifarioDao) {
    val allItems: Flow<List<TarifarioItem>> = dao.observeAll()
        .map { list -> list.map { it.toDomain() } }

    suspend fun ensureDefaultsSeeded() {
        if (dao.countAll() == 0) {
            val now = System.currentTimeMillis()
            DefaultTarifarioItems.entries(now).forEach { item ->
                dao.insert(item.toEntity())
            }
        }
    }

    suspend fun getAllSnapshot(): List<TarifarioItem> =
        dao.getAllSnapshot().map { it.toDomain() }

    suspend fun getById(id: Long): TarifarioItem? =
        dao.getById(id)?.toDomain()

    suspend fun saveItem(item: TarifarioItem): Long {
        val now = System.currentTimeMillis()
        val cleanName = item.name.trim()
        val cleanCategory = item.category.trim().ifBlank { "General" }
        val normalized = item.copy(
            name = cleanName,
            category = cleanCategory,
            price = item.price.coerceAtLeast(0.0),
            updatedAtMillis = if (item.updatedAtMillis > 0L) item.updatedAtMillis else now
        )
        return if (normalized.id == 0L) {
            dao.insert(normalized.copy(updatedAtMillis = now).toEntity())
        } else {
            val updated = normalized.copy(updatedAtMillis = now)
            dao.update(updated.toEntity())
            updated.id
        }
    }

    suspend fun deleteItem(id: Long) {
        dao.deleteById(id)
    }

    suspend fun applyBulkPercentage(
        percent: Double,
        roundToHundreds: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TarifarioItem> {
        val current = dao.getAllSnapshot().map { it.toDomain() }
        val updated = TarifarioCalculator.applyBulkPercentage(
            items = current,
            percent = percent,
            roundToHundreds = roundToHundreds,
            nowMillis = nowMillis
        )
        updated.forEach { item ->
            dao.update(item.toEntity())
        }
        return updated
    }

    suspend fun upsertFromSync(item: TarifarioItem) {
        val all = dao.getAllSnapshot()
        val match = all.firstOrNull {
            syncKey(it.name, it.category) == syncKey(item.name, item.category)
        }
        val entity = if (match != null) {
            item.copy(id = match.id).toEntity()
        } else {
            item.copy(id = 0L).toEntity()
        }
        dao.insert(entity)
    }

    suspend fun deleteBySyncKeyFromSync(name: String, category: String) {
        val targetKey = syncKey(name, category)
        val match = dao.getAllSnapshot().firstOrNull {
            syncKey(it.name, it.category) == targetKey
        }
        if (match != null) {
            dao.deleteById(match.id)
        }
    }

    private fun syncKey(name: String, category: String): String =
        "${name.trim().lowercase(Locale.ROOT)}|${category.trim().lowercase(Locale.ROOT)}"
}
