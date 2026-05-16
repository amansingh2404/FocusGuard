package com.focusguard.app.domain.usecase.ai

import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.AiBreakdownResult
import java.util.UUID
import javax.inject.Inject

class OfflineBreakdownStrategy @Inject constructor() {
    fun breakdown(task: Task): Result<AiBreakdownResult> = runCatching {
        val templates = when (task.priority) {
            Priority.CRITICAL -> listOf("Immediate triage and scope" to 15, "Core execution part 1" to 45, "Core execution part 2" to 45, "Validation and sign-off" to 20)
            Priority.HIGH     -> listOf("Plan and outline" to 20, "Primary work block" to 90, "Review and polish" to 25)
            else              -> listOf("Research and gather requirements" to 30, "Initial draft / implementation" to 60, "Review and refinement" to 30, "Final check and submission" to 15)
        }
        val subtasks = templates.mapIndexed { idx, (title, mins) ->
            Subtask(UUID.randomUUID().toString(), task.id, title, mins, null, false, idx)
        }
        AiBreakdownResult(subtasks, "Offline breakdown — review and adjust", subtasks.sumOf { it.estimatedMinutes })
    }
}
