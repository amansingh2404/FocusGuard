package com.focusguard.app.domain.usecase.task

import com.focusguard.app.domain.entity.Task
import com.focusguard.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTasksUseCase @Inject constructor(private val repo: TaskRepository) {
    operator fun invoke(): Flow<List<Task>> = repo.observeAllTasks()
}
