package com.focusguard.app.presentation.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboard(viewModel: AnalyticsViewModel = hiltViewModel()) {
    val summary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val weekly  by viewModel.weeklyData.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Analytics") }) }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Focus", "${summary?.focusMinutes ?: 0}m", Modifier.weight(1f))
                    StatCard("Tasks", "${summary?.tasksCompleted ?: 0}", Modifier.weight(1f))
                    StatCard("Streak", "${summary?.streakDay ?: 0}d", Modifier.weight(1f))
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("This Week", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        if (weekly.isEmpty()) Text("No focus data yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        else {
                            val max = weekly.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: 1
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                weekly.forEach { (d, m) ->
                                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                                        Text("${m}m", style = MaterialTheme.typography.labelSmall)
                                        LinearProgressIndicator({ m.toFloat() / max }, Modifier.height(60.dp).width(28.dp))
                                        Text(d.format(DateTimeFormatter.ofPattern("EEE")), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                val s = summary?.streakDay ?: 0
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Current Streak", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(if (s > 0) "$s day${if (s != 1) "s" else ""} in a row! Keep it up!" else "Start your streak today!")
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
