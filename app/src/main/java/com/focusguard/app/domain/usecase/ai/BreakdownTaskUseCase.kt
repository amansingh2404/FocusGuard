package com.focusguard.app.domain.usecase.ai

import com.focusguard.app.common.recoverWith
import com.focusguard.app.domain.repository.*
import javax.inject.Inject

class BreakdownTaskUseCase @Inject constructor(
    private val aiRepository: AiRepository,
    private val taskRepository: TaskRepository,
    private val offlineFallback: OfflineBreakdownStrategy
) {
    suspend operator fun invoke(taskId: String): Result<AiBreakdownResult> {
        val task = taskRepository.getTaskById(taskId)
            ?: return Result.failure(NoSuchElementException("Task $taskId not found"))
        val result = aiRepository.breakdownTask(task).recoverWith { offlineFallback.breakdown(task) }
        result.onSuccess { breakdown ->
            taskRepository.saveSubtasks(taskId, breakdown.subtasks)
            taskRepository.updateTask(task.copy(aiBreakdownRequested = true))
        }
        return result
    }
}
