package com.focusguard.app.domain.repository

import com.focusguard.app.domain.entity.Subtask
import com.focusguard.app.domain.entity.Task

data class AiBreakdownResult(
    val subtasks: List<Subtask>,
    val suggestedSchedule: String,
    val totalEstimatedMinutes: Int
)
interface AiRepository {
    suspend fun breakdownTask(task: Task): Result<AiBreakdownResult>
}
