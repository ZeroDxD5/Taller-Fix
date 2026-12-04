package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.DiagnosticCategory
import com.example.model.TechnicianTip

@Entity(tableName = "diagnostic_checklist_progress")
data class DiagnosticChecklistEntity(
    @PrimaryKey val id: String,
    val scopeKey: String,
    val categoryKey: String,
    val stepIndex: Int,
    val isCompleted: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "technician_tips")
data class TechnicianTipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryKey: String,
    val title: String,
    val content: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

fun TechnicianTipEntity.toDomain(): TechnicianTip = TechnicianTip(
    id = id,
    category = if (categoryKey == "SIGNAL_CAMERA") {
        DiagnosticCategory.SIGNAL_WIFI
    } else {
        runCatching { DiagnosticCategory.valueOf(categoryKey) }
            .getOrDefault(DiagnosticCategory.BATTERY)
    },
    title = title,
    content = content,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun TechnicianTip.toEntity(): TechnicianTipEntity = TechnicianTipEntity(
    id = id,
    categoryKey = category.name,
    title = title,
    content = content,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)
