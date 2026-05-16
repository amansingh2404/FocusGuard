package com.focusguard.app.presentation.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.app.domain.entity.Subtask

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(taskId: String, onBack: () -> Unit, viewModel: AiBreakdownViewModel = hiltViewModel()) {
    val state by viewModel.breakdownState.collectAsStateWithLifecycle()
    val subtasks by viewModel.subtasks.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Task Detail") }, navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } }) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { AiBreakdownSection(state, subtasks, viewModel::requestBreakdown) }
        }
    }
}

@Composable
fun AiBreakdownSection(state: BreakdownState, subtasks: List<Subtask>, onRequest: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("AI Task Breakdown", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            when (state) {
                is BreakdownState.Idle    -> if (subtasks.isEmpty()) OutlinedButton(onRequest, Modifier.fillMaxWidth()) { Text("Break down with AI") } else SubtaskTimeline(subtasks)
                is BreakdownState.Loading -> { LinearProgressIndicator(Modifier.fillMaxWidth()); Spacer(Modifier.height(8.dp)); Text("Analyzing task...", style = MaterialTheme.typography.bodySmall) }
                is BreakdownState.Success -> { Text(state.result.suggestedSchedule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(Modifier.height(8.dp)); SubtaskTimeline(subtasks) }
                is BreakdownState.Error   -> { Text(state.message, color = MaterialTheme.colorScheme.error); TextButton(onRequest) { Text("Retry") } }
            }
        }
    }
}

@Composable
fun SubtaskTimeline(subtasks: List<Subtask>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        subtasks.forEach { s ->
            Row(verticalAlignment = Alignment.Top) {
                Surface(Modifier.size(8.dp).offset(y = 6.dp), color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.small) {}
                Spacer(Modifier.width(12.dp))
                Column { Text(s.title, style = MaterialTheme.typography.bodyMedium); Text("~${s.estimatedMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}
