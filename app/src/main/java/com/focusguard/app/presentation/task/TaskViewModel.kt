package com.focusguard.app.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusguard.app.domain.entity.*
import com.focusguard.app.domain.usecase.ai.BreakdownTaskUseCase
import com.focusguard.app.domain.usecase.task.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class TaskListUiState {
    object Loading : TaskListUiState()
    object Empty : TaskListUiState()
    data class Success(val tasks: List<Task>) : TaskListUiState()
    data class Error(val message: String) : TaskListUiState()
}
sealed class TaskUiEvent {
    data class TaskCreated(val taskId: String) : TaskUiEvent()
    data class Error(val message: String) : TaskUiEvent()
    object TaskDeleted : TaskUiEvent()
}

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val breakdownTaskUseCase: BreakdownTaskUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<TaskListUiState>(TaskListUiState.Loading)
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()
    private val _events = Channel<TaskUiEvent>()
    val events = _events.receiveAsFlow()
    init {
        viewModelScope.launch {
            getTasksUseCase()
                .catch { _uiState.value = TaskListUiState.Error(it.message ?: "Error") }
                .collect { tasks -> _uiState.value = if (tasks.isEmpty()) TaskListUiState.Empty else TaskListUiState.Success(tasks) }
        }
    }
    fun createTask(params: CreateTaskParams) {
        viewModelScope.launch {
            createTaskUseCase(params)
                .onSuccess { task -> _events.send(TaskUiEvent.TaskCreated(task.id)); launch { breakdownTaskUseCase(task.id) } }
                .onFailure { _events.send(TaskUiEvent.Error(it.message ?: "Failed to create task")) }
        }
    }
    fun updateStatus(taskId: String, status: TaskStatus) {
        viewModelScope.launch { updateTaskStatusUseCase(taskId, status).onFailure { _events.send(TaskUiEvent.Error("Failed to update")) } }
    }
    fun deleteTask(taskId: String) {
        viewModelScope.launch { deleteTaskUseCase(taskId).onSuccess { _events.send(TaskUiEvent.TaskDeleted) } }
    }
}
