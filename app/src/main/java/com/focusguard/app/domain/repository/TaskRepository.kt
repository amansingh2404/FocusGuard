package com.focusguard.app.domain.repository

import com.focusguard.app.domain.entity.*
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeAllTasks(): Flow<List<Task>>
    fun observeTasksByStatus(status: TaskStatus): Flow<List<Task>>
    fun observeSubtasks(taskId: String): Flow<List<Subtask>>
    suspend fun getTaskById(id: String): Task?
    suspend fun createTask(task: Task): Result<Task>
    suspend fun updateTask(task: Task): Result<Unit>
    suspend fun deleteTask(id: String): Result<Unit>
    suspend fun updateTaskStatus(id: String, status: TaskStatus): Result<Unit>
    suspend fun saveSubtasks(taskId: String, subtasks: List<Subtask>): Result<Unit>
}
