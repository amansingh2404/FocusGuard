package com.focusguard.app.data.local.dao

import androidx.room.*
import com.focusguard.app.data.local.entity.SubtaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubtaskDao {
    @Query("SELECT * FROM subtasks WHERE parentTaskId = :taskId ORDER BY orderIndex ASC")
    fun observeByTaskId(taskId: String): Flow<List<SubtaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subtasks: List<SubtaskEntity>)

    @Query("DELETE FROM subtasks WHERE parentTaskId = :taskId")
    suspend fun deleteByTaskId(taskId: String)

    @Query("UPDATE subtasks SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompleted(id: String, completed: Boolean)
}
