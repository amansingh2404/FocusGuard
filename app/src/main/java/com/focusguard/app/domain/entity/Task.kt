package com.focusguard.app.domain.entity

import java.time.Instant

data class Task(
    val id: String, val title: String, val description: String,
    val deadline: Instant, val priority: Priority, val status: TaskStatus,
    val subtasks: List<Subtask> = emptyList(), val createdAt: Instant,
    val aiBreakdownRequested: Boolean = false
)
enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class TaskStatus { PENDING, IN_PROGRESS, COMPLETED, CANCELLED }
