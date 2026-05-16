package com.focusguard.app.presentation.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusguard.app.domain.entity.Priority
import com.focusguard.app.domain.usecase.task.CreateTaskParams
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskSheet(onDismiss: () -> Unit, onConfirm: (CreateTaskParams) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadlineText by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var titleErr by remember { mutableStateOf(false) }
    var deadlineErr by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp).verticalScroll(rememberScrollState())) {
            Text("New Task", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(title, { title = it; titleErr = false }, label = { Text("Title *") }, isError = titleErr, supportingText = { if (titleErr) Text("Required") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(deadlineText, { deadlineText = it; deadlineErr = false }, label = { Text("Deadline *") }, placeholder = { Text("2025-12-31 18:00") }, isError = deadlineErr, supportingText = { if (deadlineErr) Text("Format: yyyy-MM-dd HH:mm") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("Priority", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.values().forEach { p -> FilterChip(priority == p, { priority = p }, { Text(p.name) }) }
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = {
                titleErr = title.isBlank()
                val dl = runCatching { LocalDateTime.parse(deadlineText.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")).atZone(ZoneId.systemDefault()).toInstant() }.getOrNull()
                deadlineErr = dl == null
                if (!titleErr && !deadlineErr && dl != null) onConfirm(CreateTaskParams(title, description, dl, priority))
            }, modifier = Modifier.fillMaxWidth()) { Text("Create Task") }
            Spacer(Modifier.height(32.dp))
        }
    }
}
