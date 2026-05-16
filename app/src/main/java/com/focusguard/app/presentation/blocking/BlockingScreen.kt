package com.focusguard.app.presentation.blocking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.app.domain.entity.BlockMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockingScreen(viewModel: BlockingViewModel = hiltViewModel()) {
    val rules by viewModel.blockRules.collectAsStateWithLifecycle()
    val mode  by viewModel.blockMode.collectAsStateWithLifecycle()
    val apps  = remember { viewModel.getInstalledApps() }
    Scaffold(topBar = { TopAppBar(title = { Text("App Blocking") }) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { BlockModeSelector(mode, viewModel::setGlobalMode) }
            item { Text("Installed Apps", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp)) }
            items(apps, key = { it.packageName }) { app ->
                val blocked = rules.find { it.packageName == app.packageName }?.isEnabled == true
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(app.appName, style = MaterialTheme.typography.bodyMedium)
                            Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(blocked, { viewModel.toggleAppBlock(app.packageName, app.appName, it) })
                    }
                }
            }
        }
    }
}

@Composable
fun BlockModeSelector(selected: BlockMode, onSelect: (BlockMode) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Blocking Mode", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            BlockMode.values().forEach { mode ->
                val desc = when (mode) {
                    BlockMode.NORMAL   -> "Show 3 quotes then 5 min unlock"
                    BlockMode.MODERATE -> "Wait 15-35 min then 5 min unlock"
                    BlockMode.STRICT   -> "No override until all tasks complete"
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected == mode, { onSelect(mode) })
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(mode.name, style = MaterialTheme.typography.bodyMedium)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
