package com.example.data

import com.example.model.DefaultSuppliers
import com.example.model.SupplierProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SupplierRepository(
    private val dao: SupplierDao
) {
    val allSuppliers: Flow<List<SupplierProvider>> =
        dao.getAllSuppliers().map { list -> list.map { it.toDomain() } }

    suspend fun ensureDefaultsSeeded() {
        if (dao.getCount() == 0) {
            dao.insertSuppliers(DefaultSuppliers.entries().map { it.toEntity() })
        }
    }

    suspend fun getEnabledSuppliersSnapshot(): List<SupplierProvider> {
        ensureDefaultsSeeded()
        return dao.getAllSuppliersSnapshot()
            .map { it.toDomain() }
            .filter { it.isEnabled }
    }

    suspend fun addSupplier(name: String, searchUrlTemplate: String): Long {
        val normalizedUrl = normalizeSearchTemplate(searchUrlTemplate)
        return dao.insertSupplier(
            SupplierEntity(
                name = name.trim(),
                searchUrlTemplate = normalizedUrl,
                isEnabled = true,
                isDefault = false,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setSupplierEnabled(supplierId: Long, isEnabled: Boolean) {
        dao.setSupplierEnabled(supplierId, isEnabled)
    }

    suspend fun deleteSupplier(supplierId: Long) {
        dao.deleteById(supplierId)
    }

    suspend fun restoreDefaultSuppliersIfMissing() {
        val existingUrls = dao.getAllSuppliersSnapshot()
            .map { it.searchUrlTemplate.trim().lowercase() }
            .toSet()
        val missing = DefaultSuppliers.entries()
            .filter { it.searchUrlTemplate.trim().lowercase() !in existingUrls }
        if (missing.isNotEmpty()) {
            dao.insertSuppliers(missing.map { it.toEntity() })
        }
    }

    companion object {
        fun normalizeSearchTemplate(rawUrl: String): String {
            var trimmed = rawUrl.trim()
            if (!trimmed.startsWith("http://", ignoreCase = true) &&
                !trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed = "https://$trimmed"
            }
            if (!trimmed.contains("{QUERY}")) {
                trimmed = if (trimmed.contains("?")) {
                    if (trimmed.endsWith("?") || trimmed.endsWith("&")) {
                        "${trimmed}q={QUERY}"
                    } else {
                        "$trimmed&q={QUERY}"
                    }
                } else {
                    val base = trimmed.trimEnd('/')
                    "$base/search/?q={QUERY}"
                }
            }
            return trimmed
        }
    }
}
