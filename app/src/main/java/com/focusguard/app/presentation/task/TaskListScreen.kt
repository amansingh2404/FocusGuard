package com.focusguard.app.presentation.task

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.app.common.toFormattedString
import com.focusguard.app.domain.entity.*
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(onTaskClick: (String) -> Unit, viewModel: TaskViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showCreate by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.events.collect {
            when (it) {
                is TaskUiEvent.Error       -> snackbar.showSnackbar(it.message)
                is TaskUiEvent.TaskCreated -> onTaskClick(it.taskId)
                TaskUiEvent.TaskDeleted    -> snackbar.showSnackbar("Task deleted")
            }
        }
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text("My Tasks") }) },
        floatingActionButton = { FloatingActionButton({ showCreate = true }) { Icon(Icons.Default.Add, "Add") } },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = uiState) {
                is TaskListUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is TaskListUiState.Empty   -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No tasks yet!", style = MaterialTheme.typography.titleMedium)
                    Text("Tap + to get started", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is TaskListUiState.Success -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.tasks, key = { it.id }) { task ->
                        TaskCard(task, { onTaskClick(task.id) }, { viewModel.updateStatus(task.id, it) }, { viewModel.deleteTask(task.id) })
                    }
                }
                is TaskListUiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            }
        }
        if (showCreate) CreateTaskSheet(onDismiss = { showCreate = false }, onConfirm = { p -> viewModel.createTask(p); showCreate = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(task: Task, onClick: () -> Unit, onStatusChange: (TaskStatus) -> Unit, onDelete: () -> Unit) {
    val isOverdue = remember(task) { task.deadline.isBefore(Instant.now()) && task.status != TaskStatus.COMPLETED }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.width(4.dp).height(48.dp), color = when (task.priority) {
                Priority.CRITICAL -> MaterialTheme.colorScheme.error
                Priority.HIGH     -> MaterialTheme.colorScheme.tertiary
                Priority.MEDIUM   -> MaterialTheme.colorScheme.primary
                Priority.LOW      -> MaterialTheme.colorScheme.outline
            }, shape = MaterialTheme.shapes.small) {}
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.status == TaskStatus.COMPLETED) TextDecoration.LineThrough else null)
                Text(task.deadline.toFormattedString(), style = MaterialTheme.typography.bodySmall,
                    color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                if (task.subtasks.isNotEmpty()) {
                    val done = task.subtasks.count { it.isCompleted }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator({ done.toFloat() / task.subtasks.size }, Modifier.fillMaxWidth())
                    Text("$done/${task.subtasks.size} subtasks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Checkbox(task.status == TaskStatus.COMPLETED, { onStatusChange(if (it) TaskStatus.COMPLETED else TaskStatus.PENDING) })
                IconButton(onDelete, Modifier.size(24.dp)) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}
