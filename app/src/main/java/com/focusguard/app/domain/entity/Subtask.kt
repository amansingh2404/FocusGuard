package com.focusguard.app.domain.entity

import java.time.Instant

data class Subtask(
    val id: String, val parentTaskId: String, val title: String,
    val estimatedMinutes: Int, val scheduledStart: Instant?,
    val isCompleted: Boolean = false, val order: Int
)
