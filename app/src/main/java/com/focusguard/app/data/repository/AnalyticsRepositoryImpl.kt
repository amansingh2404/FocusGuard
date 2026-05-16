package com.focusguard.app.data.repository

import com.focusguard.app.data.local.dao.*
import com.focusguard.app.data.local.entity.FocusSessionEntity
import com.focusguard.app.domain.entity.DailySummary
import com.focusguard.app.domain.repository.AnalyticsRepository
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject

class AnalyticsRepositoryImpl @Inject constructor(
    private val focusSessionDao: FocusSessionDao,
    private val taskDao: TaskDao
) : AnalyticsRepository {
    override suspend fun startFocusSession(): String {
        val id = UUID.randomUUID().toString()
        focusSessionDao.insert(FocusSessionEntity(id, System.currentTimeMillis(), null)); return id
    }
    override suspend fun endFocusSession(id: String) = focusSessionDao.updateEnd(id, System.currentTimeMillis())
    override suspend fun getDailySummary(date: LocalDate): DailySummary {
        val z = ZoneId.systemDefault()
        val s = date.atStartOfDay(z).toInstant().toEpochMilli()
        val e = date.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli()
        return DailySummary(date, focusSessionDao.getFocusMinutesInRange(s, e), taskDao.countCompletedInRange(s, e), focusSessionDao.getSessionsInRange(s, e).size, computeStreak())
    }
    override suspend fun getWeeklyFocusData() = (6 downTo 0).map { d -> val date = LocalDate.now().minusDays(d.toLong()); date to getDailySummary(date).focusMinutes }
    override suspend fun computeStreak(): Int {
        val z = ZoneId.systemDefault(); var streak = 0; var date = LocalDate.now()
        while (true) {
            val s = date.atStartOfDay(z).toInstant().toEpochMilli(); val e = date.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli()
            if (focusSessionDao.getFocusMinutesInRange(s, e) == 0) break; streak++; date = date.minusDays(1)
        }; return streak
    }
}
