package com.focusguard.app.domain.entity

import java.time.Instant
import java.time.LocalDate

data class FocusSession(
    val id: String, val startTime: Instant, val endTime: Instant?,
    val tasksCompletedDuringSession: Int = 0
)
data class DailySummary(
    val date: LocalDate, val focusMinutes: Int, val tasksCompleted: Int,
    val sessionsCount: Int, val streakDay: Int
)
