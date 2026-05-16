package com.focusguard.app.domain.usecase.task

import com.focusguard.app.domain.entity.TaskStatus
import com.focusguard.app.domain.repository.TaskRepository
import javax.inject.Inject

class UpdateTaskStatusUseCase @Inject constructor(private val repo: TaskRepository) {
    suspend operator fun invoke(taskId: String, status: TaskStatus): Result<Unit> =
        repo.updateTaskStatus(taskId, status)
}
