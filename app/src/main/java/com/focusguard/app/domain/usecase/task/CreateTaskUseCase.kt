package com.focusguard.app.domain.usecase.task

import com.focusguard.app.common.TimeProvider
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.TaskRepository
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class CreateTaskParams(
    val title: String, val description: String,
    val deadline: Instant, val priority: Priority
)

class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val timeProvider: TimeProvider
) {
    suspend operator fun invoke(params: CreateTaskParams): Result<Task> {
        if (params.title.isBlank())
            return Result.failure(IllegalArgumentException("Title cannot be empty"))
        if (params.deadline.isBefore(timeProvider.now()))
            return Result.failure(IllegalArgumentException("Deadline must be in the future"))
        val task = Task(
            id = UUID.randomUUID().toString(), title = params.title.trim(),
            description = params.description.trim(), deadline = params.deadline,
            priority = params.priority, status = TaskStatus.PENDING, createdAt = timeProvider.now()
        )
        return taskRepository.createTask(task)
    }
}
