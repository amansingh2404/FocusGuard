package com.focusguard.app.domain.usecase.task

import com.focusguard.app.domain.entity.Subtask
import com.focusguard.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSubtasksUseCase @Inject constructor(private val repo: TaskRepository) {
    operator fun invoke(taskId: String): Flow<List<Subtask>> = repo.observeSubtasks(taskId)
}
