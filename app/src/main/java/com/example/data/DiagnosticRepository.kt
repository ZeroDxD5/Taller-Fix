package com.example.data

import com.example.model.DiagnosticCategory
import com.example.model.TechnicianTip
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DiagnosticRepository(
    private val dao: DiagnosticDao
) {
    fun observeCompletedSteps(
        scopeKey: String,
        category: DiagnosticCategory
    ): Flow<Set<Int>> {
        return dao.observeChecklistProgress(scopeKey, category.name).map { entries ->
            entries.filter { it.isCompleted }.map { it.stepIndex }.toSet()
        }
    }

    suspend fun setStepCompleted(
        scopeKey: String,
        category: DiagnosticCategory,
        stepIndex: Int,
        completed: Boolean
    ) {
        dao.upsertChecklistStep(
            DiagnosticChecklistEntity(
                id = buildStepProgressId(scopeKey, category, stepIndex),
                scopeKey = scopeKey,
                categoryKey = category.name,
                stepIndex = stepIndex,
                isCompleted = completed,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetChecklist(scopeKey: String, category: DiagnosticCategory) {
        dao.clearChecklistProgress(scopeKey, category.name)
    }

    fun observeTips(category: DiagnosticCategory): Flow<List<TechnicianTip>> {
        return dao.observeTipsByCategory(category.name).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun saveTip(
        id: Long,
        category: DiagnosticCategory,
        title: String,
        content: String
    ) {
        val now = System.currentTimeMillis()
        if (id == 0L) {
            dao.insertTip(
                TechnicianTipEntity(
                    categoryKey = category.name,
                    title = title.trim(),
                    content = content.trim(),
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        } else {
            dao.updateTip(
                TechnicianTipEntity(
                    id = id,
                    categoryKey = category.name,
                    title = title.trim(),
                    content = content.trim(),
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
    }

    suspend fun deleteTip(tipId: Long) {
        dao.deleteTipById(tipId)
    }

    companion object {
        fun scopeForOrder(orderId: Long?): String =
            if (orderId != null && orderId > 0L) "order_$orderId" else "quick_ref"

        fun buildStepProgressId(
            scopeKey: String,
            category: DiagnosticCategory,
            stepIndex: Int
        ): String = "$scopeKey|${category.name}|$stepIndex"
    }
}
