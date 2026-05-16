package com.focusguard.app.domain.repository

import com.focusguard.app.domain.entity.DailySummary
import java.time.LocalDate

interface AnalyticsRepository {
    suspend fun startFocusSession(): String
    suspend fun endFocusSession(sessionId: String)
    suspend fun getDailySummary(date: LocalDate): DailySummary
    suspend fun getWeeklyFocusData(): List<Pair<LocalDate, Int>>
    suspend fun computeStreak(): Int
}
