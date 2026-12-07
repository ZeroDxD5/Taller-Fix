package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.DefaultWorkshopTags
import com.example.model.TagColorOption
import com.example.model.WorkshopTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(
    tableName = "workshop_tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class WorkshopTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val colorOption: TagColorOption = TagColorOption.BLUE,
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun WorkshopTagEntity.toDomain(): WorkshopTag = WorkshopTag(
    id = id,
    name = name,
    colorOption = colorOption,
    createdAtMillis = createdAtMillis
)

fun WorkshopTag.toEntity(): WorkshopTagEntity = WorkshopTagEntity(
    id = id,
    name = name,
    colorOption = colorOption,
    createdAtMillis = createdAtMillis
)

@Dao
interface WorkshopTagDao {
    @Query("SELECT * FROM workshop_tags ORDER BY createdAtMillis ASC, id ASC")
    fun getAllTags(): Flow<List<WorkshopTagEntity>>

    @Query("SELECT * FROM workshop_tags ORDER BY createdAtMillis ASC, id ASC")
    suspend fun getAllTagsSnapshot(): List<WorkshopTagEntity>

    @Query("SELECT COUNT(*) FROM workshop_tags")
    suspend fun countTags(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: WorkshopTagEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTagsIgnore(tags: List<WorkshopTagEntity>): List<Long>

    @Query("DELETE FROM workshop_tags WHERE id = :tagId")
    suspend fun deleteTagById(tagId: Long)
}

class WorkshopTagRepository(
    private val dao: WorkshopTagDao
) {
    val allTags: Flow<List<WorkshopTag>> = dao.getAllTags().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureDefaultsSeeded() {
        if (dao.countTags() == 0) {
            dao.insertTagsIgnore(DefaultWorkshopTags.entries().map { it.toEntity() })
        }
    }

    suspend fun createTag(name: String, colorOption: TagColorOption) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        dao.insertTag(
            WorkshopTagEntity(
                name = cleanName,
                colorOption = colorOption,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteTag(tagId: Long) {
        dao.deleteTagById(tagId)
    }

    suspend fun getAllTagsSnapshot(): List<WorkshopTag> =
        dao.getAllTagsSnapshot().map { it.toDomain() }

    suspend fun restoreTagsMerge(tags: List<WorkshopTag>) {
        if (tags.isEmpty()) return
        dao.insertTagsIgnore(tags.map { it.copy(id = 0L).toEntity() })
    }
}

@Entity(tableName = "cash_movements")
data class CashMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: CashMovementType,
    val category: String,
    val description: String,
    val amount: Double,
    val timestampMillis: Long = System.currentTimeMillis()
)

fun CashMovementEntity.toDomain(): CashMovement = CashMovement(
    id = id,
    type = type,
    category = category,
    description = description,
    amount = amount,
    timestampMillis = timestampMillis
)

fun CashMovement.toEntity(): CashMovementEntity = CashMovementEntity(
    id = id,
    type = type,
    category = category,
    description = description,
    amount = amount,
    timestampMillis = timestampMillis
)

@Dao
interface CashMovementDao {
    @Query("SELECT * FROM cash_movements ORDER BY timestampMillis DESC, id DESC")
    fun getAllMovements(): Flow<List<CashMovementEntity>>

    @Query("SELECT * FROM cash_movements ORDER BY timestampMillis DESC, id DESC")
    suspend fun getAllMovementsSnapshot(): List<CashMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: CashMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovements(movements: List<CashMovementEntity>)

    @Update
    suspend fun updateMovement(movement: CashMovementEntity)

    @Query("DELETE FROM cash_movements WHERE id = :movementId")
    suspend fun deleteMovementById(movementId: Long)

    @Query("DELETE FROM cash_movements")
    suspend fun deleteAll()
}

class CashMovementRepository(
    private val dao: CashMovementDao
) {
    val allMovements: Flow<List<CashMovement>> = dao.getAllMovements().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun saveMovement(movement: CashMovement): Long {
        return dao.insertMovement(movement.toEntity())
    }

    suspend fun deleteMovement(movementId: Long) {
        dao.deleteMovementById(movementId)
    }

    suspend fun getAllMovementsSnapshot(): List<CashMovement> =
        dao.getAllMovementsSnapshot().map { it.toDomain() }

    suspend fun getById(movementId: Long): CashMovement? =
        dao.getAllMovementsSnapshot().find { it.id == movementId }?.toDomain()

    suspend fun insertMovementFromSync(movement: CashMovement) {
        val key = "${movement.type.name}|${movement.timestampMillis}|${(movement.amount * 100.0).toLong()}|${movement.description.trim().lowercase()}"
        val exists = dao.getAllMovementsSnapshot().any {
            "${it.type.name}|${it.timestampMillis}|${(it.amount * 100.0).toLong()}|${it.description.trim().lowercase()}" == key
        }
        if (!exists) {
            dao.insertMovement(movement.copy(id = 0L).toEntity())
        }
    }

    suspend fun deleteMovementBySyncKeyFromSync(
        type: CashMovementType,
        timestampMillis: Long,
        amount: Double,
        description: String
    ) {
        val targetKey = "${type.name}|$timestampMillis|${(amount * 100.0).toLong()}|${description.trim().lowercase()}"
        val existing = dao.getAllMovementsSnapshot().find {
            "${it.type.name}|${it.timestampMillis}|${(it.amount * 100.0).toLong()}|${it.description.trim().lowercase()}" == targetKey
        } ?: return
        dao.deleteMovementById(existing.id)
    }

    suspend fun restoreMovements(movements: List<CashMovement>, replaceAll: Boolean) {
        if (replaceAll) {
            dao.deleteAll()
        }
        if (movements.isNotEmpty()) {
            val entities = if (replaceAll) {
                movements.map { it.copy(id = 0L).toEntity() }
            } else {
                val existingKeys = dao.getAllMovementsSnapshot()
                    .map { "${it.type.name}|${it.timestampMillis}|${it.amount}|${it.description.trim().lowercase()}" }
                    .toSet()
                movements
                    .filter {
                        "${it.type.name}|${it.timestampMillis}|${it.amount}|${it.description.trim().lowercase()}" !in existingKeys
                    }
                    .map { it.copy(id = 0L).toEntity() }
            }
            if (entities.isNotEmpty()) {
                dao.insertMovements(entities)
            }
        }
    }
}
