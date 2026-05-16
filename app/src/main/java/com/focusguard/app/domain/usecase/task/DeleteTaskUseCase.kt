package com.focusguard.app.domain.usecase.task

import com.focusguard.app.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(private val repo: TaskRepository) {
    suspend operator fun invoke(taskId: String): Result<Unit> = repo.deleteTask(taskId)
}
