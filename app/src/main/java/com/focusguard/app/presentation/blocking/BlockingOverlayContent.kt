package com.focusguard.app.presentation.blocking

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.focusguard.app.domain.usecase.blocking.BlockingAction
import kotlinx.coroutines.delay

@Composable
fun BlockingOverlayContent(action: BlockingAction, onUnlock: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.93f)), contentAlignment = Alignment.Center) {
        when (action) {
            is BlockingAction.ShowNormalOverlay   -> NormalOverlay(action, onUnlock)
            is BlockingAction.ShowModerateOverlay -> ModerateOverlay(action, onUnlock)
            is BlockingAction.ShowStrictOverlay   -> StrictOverlay(action)
            else -> {}
        }
    }
}

@Composable
fun NormalOverlay(action: BlockingAction.ShowNormalOverlay, onUnlock: () -> Unit) {
    var idx by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    Column(Modifier.padding(32.dp), Alignment.CenterHorizontally, Arrangement.Center) {
        Text("Stay Focused", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(24.dp))
        AnimatedContent(idx, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "q") { i ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.12f))) {
                Text(action.quotes.getOrElse(i) { "" }, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(20.dp))
            }
        }
        Spacer(Modifier.height(32.dp))
        if (!done) Button({ if (idx < action.quotes.size - 1) idx++ else done = true }) { Text(if (idx < action.quotes.size - 1) "Next Quote" else "I'm Ready") }
        else { Text("Unlocked for ${action.unlockDurationMinutes} min", color = Color.Green.copy(0.85f)); Spacer(Modifier.height(12.dp)); Button(onUnlock) { Text("Continue") } }
    }
}

@Composable
fun ModerateOverlay(action: BlockingAction.ShowModerateOverlay, onUnlock: () -> Unit) {
    var sec by remember { mutableIntStateOf(action.waitMinutes * 60) }
    LaunchedEffect(Unit) { while (sec > 0) { delay(1_000L); sec-- }; onUnlock() }
    Column(Modifier.padding(32.dp), Alignment.CenterHorizontally, Arrangement.Center) {
        Text("Keep Working", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(24.dp))
        Text("%02d:%02d".format(sec / 60, sec % 60), style = MaterialTheme.typography.displayLarge, color = Color.White)
        Spacer(Modifier.height(16.dp))
        Text("App unlocks in ${action.waitMinutes} min", color = Color.White.copy(0.7f), textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator({ 1f - sec.toFloat() / (action.waitMinutes * 60) }, Modifier.fillMaxWidth())
    }
}

@Composable
fun StrictOverlay(action: BlockingAction.ShowStrictOverlay) {
    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), Alignment.CenterHorizontally) {
        Spacer(Modifier.height(48.dp))
        Text("Focus Mode Active", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text(action.message, color = Color.White.copy(0.8f), textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))
        if (action.pendingTasks.isNotEmpty()) {
            Text("Pending Tasks", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(16.dp))
            action.pendingTasks.forEach { t ->
                Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.1f))) {
                    Column(Modifier.padding(12.dp)) {
                        Text(t.title, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Text("Priority: ${t.priority.name}", color = Color.White.copy(0.6f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
