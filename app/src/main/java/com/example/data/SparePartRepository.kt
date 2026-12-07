package com.example.data

import com.example.model.SparePart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SparePartRepository(private val dao: SparePartDao) {
    val allSpareParts: Flow<List<SparePart>> =
        dao.getAllSpareParts().map { list -> list.map { it.toDomain() } }

    suspend fun getAllSparePartsSnapshot(): List<SparePart> =
        dao.getAllSparePartsSnapshot().map { it.toDomain() }

    suspend fun saveSparePart(part: SparePart): Long {
        val now = System.currentTimeMillis()
        val entity = part.copy(updatedAtMillis = now).toEntity()
        return if (part.id == 0L) {
            dao.insertSparePart(entity)
        } else {
            dao.updateSparePart(entity)
            part.id
        }
    }

    suspend fun adjustStock(partId: Long, delta: Int) {
        dao.adjustStock(partId, delta, System.currentTimeMillis())
    }

    suspend fun getById(partId: Long): SparePart? =
        dao.getById(partId)?.toDomain()

    suspend fun upsertPartFromSync(part: SparePart) {
        val cleanName = part.name.trim()
        if (cleanName.isBlank()) return
        val targetKey = "${cleanName.lowercase()}|${part.compatibleModel.trim().lowercase()}"
        val existing = dao.getAllSparePartsSnapshot().find {
            "${it.name.trim().lowercase()}|${it.compatibleModel.trim().lowercase()}" == targetKey
        }
        if (existing != null) {
            dao.updateSparePart(part.copy(id = existing.id).toEntity())
        } else {
            dao.insertSparePart(part.copy(id = 0L).toEntity())
        }
    }

    suspend fun deletePartBySyncKeyFromSync(name: String, compatibleModel: String) {
        val targetKey = "${name.trim().lowercase()}|${compatibleModel.trim().lowercase()}"
        val existing = dao.getAllSparePartsSnapshot().find {
            "${it.name.trim().lowercase()}|${it.compatibleModel.trim().lowercase()}" == targetKey
        } ?: return
        dao.deleteById(existing.id)
    }

    suspend fun deleteSparePart(partId: Long) {
        dao.deleteById(partId)
    }
}
