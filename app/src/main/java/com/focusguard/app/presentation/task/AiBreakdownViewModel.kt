package com.focusguard.app.presentation.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusguard.app.domain.entity.Subtask
import com.focusguard.app.domain.repository.AiBreakdownResult
import com.focusguard.app.domain.usecase.ai.BreakdownTaskUseCase
import com.focusguard.app.domain.usecase.task.ObserveSubtasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

sealed class BreakdownState {
    object Idle : BreakdownState()
    object Loading : BreakdownState()
    data class Success(val result: AiBreakdownResult) : BreakdownState()
    data class Error(val message: String) : BreakdownState()
}

@HiltViewModel
class AiBreakdownViewModel @Inject constructor(
    private val breakdownTaskUseCase: BreakdownTaskUseCase,
    private val observeSubtasksUseCase: ObserveSubtasksUseCase,
    savedState: SavedStateHandle
) : ViewModel() {
    private val taskId: String = savedState.get<String>("taskId") ?: ""
    private val _state = MutableStateFlow<BreakdownState>(BreakdownState.Idle)
    val breakdownState: StateFlow<BreakdownState> = _state.asStateFlow()
    val subtasks: StateFlow<List<Subtask>> = observeSubtasksUseCase(taskId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun requestBreakdown() {
        viewModelScope.launch {
            _state.value = BreakdownState.Loading
            breakdownTaskUseCase(taskId)
                .onSuccess { _state.value = BreakdownState.Success(it) }
                .onFailure { _state.value = BreakdownState.Error(if (it is IOException) "No internet — used offline breakdown" else it.message ?: "Breakdown failed") }
        }
    }
}
