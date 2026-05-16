package com.focusguard.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.app.common.PermissionGuard
import com.focusguard.app.presentation.navigation.AppNavGraph
import com.focusguard.app.ui.theme.FocusGuardTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Launcher for the "draw over other apps" system settings page
    private val overlayPermLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* handled reactively via PermissionGuard.observePermissions */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusGuardTheme {
                MainContent(
                    onRequestOverlay      = { requestOverlayPermission() },
                    onRequestAccessibility = { openAccessibilitySettings() }
                )
            }
        }
    }

    private fun requestOverlayPermission() {
        overlayPermLauncher.launch(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName"))
        )
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
}

@Composable
private fun MainContent(
    onRequestOverlay: () -> Unit,
    onRequestAccessibility: () -> Unit
) {
    val ctx = LocalContext.current
    // Poll permissions every 3 s so the UI updates as soon as the user grants them
    val allGranted by PermissionGuard.observePermissions(ctx)
        .collectAsStateWithLifecycle(
            initialValue = PermissionGuard.hasOverlayPermission(ctx) &&
                           PermissionGuard.hasAccessibilityEnabled(ctx)
        )

    if (allGranted) {
        AppNavGraph()
    } else {
        PermissionSetupScreen(
            hasOverlay       = PermissionGuard.hasOverlayPermission(ctx),
            hasAccessibility = PermissionGuard.hasAccessibilityEnabled(ctx),
            onRequestOverlay = onRequestOverlay,
            onRequestAccessibility = onRequestAccessibility
        )
    }
}

@Composable
private fun PermissionSetupScreen(
    hasOverlay: Boolean,
    hasAccessibility: Boolean,
    onRequestOverlay: () -> Unit,
    onRequestAccessibility: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Setup Required",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "FocusGuard needs two permissions to block distracting apps.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(40.dp))

            PermissionRow(
                title       = "Display over other apps",
                description = "Shows the blocking overlay when a blocked app is opened",
                granted     = hasOverlay,
                onRequest   = onRequestOverlay
            )
            Spacer(Modifier.height(16.dp))
            PermissionRow(
                title       = "Accessibility Service",
                description = "Detects which app is currently in the foreground",
                granted     = hasAccessibility,
                onRequest   = onRequestAccessibility
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            if (granted) {
                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text("Granted", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            } else {
                Button(onClick = onRequest) { Text("Grant") }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PermissionSetupScreenPreview() {
    FocusGuardTheme {
        PermissionSetupScreen(
            hasOverlay = true,
            hasAccessibility = true,
            onRequestOverlay = {},
            onRequestAccessibility = {}
        )
    }
}
