package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosticDao {
    @Query(
        "SELECT * FROM diagnostic_checklist_progress WHERE scopeKey = :scopeKey AND categoryKey = :categoryKey"
    )
    fun observeChecklistProgress(
        scopeKey: String,
        categoryKey: String
    ): Flow<List<DiagnosticChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistStep(entity: DiagnosticChecklistEntity)

    @Query(
        "DELETE FROM diagnostic_checklist_progress WHERE scopeKey = :scopeKey AND categoryKey = :categoryKey"
    )
    suspend fun clearChecklistProgress(scopeKey: String, categoryKey: String)

    @Query("SELECT * FROM technician_tips ORDER BY updatedAtMillis DESC, id DESC")
    fun observeAllTips(): Flow<List<TechnicianTipEntity>>

    @Query("SELECT * FROM technician_tips WHERE categoryKey = :categoryKey ORDER BY updatedAtMillis DESC, id DESC")
    fun observeTipsByCategory(categoryKey: String): Flow<List<TechnicianTipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTip(tip: TechnicianTipEntity): Long

    @Update
    suspend fun updateTip(tip: TechnicianTipEntity)

    @Query("DELETE FROM technician_tips WHERE id = :tipId")
    suspend fun deleteTipById(tipId: Long)
}
