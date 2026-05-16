package com.focusguard.app.data.repository

import com.focusguard.app.data.local.dao.*
import com.focusguard.app.data.mapper.*
import com.focusguard.app.di.IoDispatcher
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.repository.TaskRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val subtaskDao: SubtaskDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : TaskRepository {
    override fun observeAllTasks() = taskDao.observeAll().map { it.map { e -> e.toDomain() } }
    override fun observeTasksByStatus(status: TaskStatus) = taskDao.observeByStatus(status.name).map { it.map { e -> e.toDomain() } }
    override fun observeSubtasks(taskId: String) = subtaskDao.observeByTaskId(taskId).map { it.map { e -> e.toDomain() } }
    override suspend fun getTaskById(id: String) = withContext(dispatcher) { taskDao.getById(id)?.toDomain() }
    override suspend fun createTask(task: Task) = withContext(dispatcher) { runCatching { taskDao.insert(task.toEntity()); task } }
    override suspend fun updateTask(task: Task) = withContext(dispatcher) { runCatching { taskDao.update(task.toEntity()) } }
    override suspend fun deleteTask(id: String) = withContext(dispatcher) { runCatching { taskDao.deleteById(id) } }
    override suspend fun updateTaskStatus(id: String, status: TaskStatus) = withContext(dispatcher) { runCatching { taskDao.updateStatus(id, status.name) } }
    override suspend fun saveSubtasks(taskId: String, subtasks: List<Subtask>) = withContext(dispatcher) {
        runCatching { subtaskDao.deleteByTaskId(taskId); subtaskDao.insertAll(subtasks.map { it.toEntity() }) }
    }
}
