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

    suspend fun deleteSparePart(partId: Long) {
        dao.deleteById(partId)
    }
}
