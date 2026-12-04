package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.SparePart

@Entity(tableName = "spare_parts")
data class SparePartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val compatibleModel: String,
    val stockQuantity: Int,
    val unitCost: Double,
    val updatedAtMillis: Long
)

fun SparePartEntity.toDomain(): SparePart = SparePart(
    id = id,
    name = name,
    compatibleModel = compatibleModel,
    stockQuantity = stockQuantity,
    unitCost = unitCost,
    updatedAtMillis = updatedAtMillis
)

fun SparePart.toEntity(): SparePartEntity = SparePartEntity(
    id = id,
    name = name,
    compatibleModel = compatibleModel,
    stockQuantity = stockQuantity,
    unitCost = unitCost,
    updatedAtMillis = updatedAtMillis
)
