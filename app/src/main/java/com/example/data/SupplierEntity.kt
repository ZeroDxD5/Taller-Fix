package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.SupplierProvider

@Entity(tableName = "supplier_providers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val searchUrlTemplate: String,
    val isEnabled: Boolean,
    val isDefault: Boolean,
    val createdAtMillis: Long
)

fun SupplierEntity.toDomain(): SupplierProvider = SupplierProvider(
    id = id,
    name = name,
    searchUrlTemplate = searchUrlTemplate,
    isEnabled = isEnabled,
    isDefault = isDefault,
    createdAtMillis = createdAtMillis
)

fun SupplierProvider.toEntity(): SupplierEntity = SupplierEntity(
    id = id,
    name = name,
    searchUrlTemplate = searchUrlTemplate,
    isEnabled = isEnabled,
    isDefault = isDefault,
    createdAtMillis = createdAtMillis
)
