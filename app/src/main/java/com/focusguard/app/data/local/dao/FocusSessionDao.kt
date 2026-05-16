package com.focusguard.app.data.local.dao

import androidx.room.*
import com.focusguard.app.data.local.entity.FocusSessionEntity

@Dao
interface FocusSessionDao {
    @Insert
    suspend fun insert(session: FocusSessionEntity)

    @Query("UPDATE focus_sessions SET endEpoch = :endEpoch WHERE id = :id")
    suspend fun updateEnd(id: String, endEpoch: Long)

    @Query("SELECT * FROM focus_sessions WHERE startEpoch BETWEEN :from AND :to")
    suspend fun getSessionsInRange(from: Long, to: Long): List<FocusSessionEntity>

    @Query("SELECT COALESCE(SUM(CASE WHEN endEpoch IS NOT NULL THEN (endEpoch - startEpoch) / 60000 ELSE 0 END), 0) FROM focus_sessions WHERE startEpoch BETWEEN :from AND :to")
    suspend fun getFocusMinutesInRange(from: Long, to: Long): Int
}
