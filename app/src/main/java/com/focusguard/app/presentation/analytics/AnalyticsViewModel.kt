package com.focusguard.app.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusguard.app.domain.entity.DailySummary
import com.focusguard.app.domain.repository.AnalyticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(private val repo: AnalyticsRepository) : ViewModel() {
    private val _summary = MutableStateFlow<DailySummary?>(null)
    val todaySummary: StateFlow<DailySummary?> = _summary.asStateFlow()
    private val _weekly = MutableStateFlow<List<Pair<LocalDate, Int>>>(emptyList())
    val weeklyData: StateFlow<List<Pair<LocalDate, Int>>> = _weekly.asStateFlow()
    init { loadData() }
    fun loadData() { viewModelScope.launch { _summary.value = repo.getDailySummary(LocalDate.now()); _weekly.value = repo.getWeeklyFocusData() } }
}
