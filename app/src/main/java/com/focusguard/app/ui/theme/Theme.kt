package com.focusguard.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary   = Color(0xFF4A6CF7),
    secondary = Color(0xFF6B7EFF),
    tertiary  = Color(0xFF7C4DFF),
    error     = Color(0xFFD32F2F)
)
private val DarkColors = darkColorScheme(
    primary   = Color(0xFF7B9FFF),
    secondary = Color(0xFF9BB0FF),
    tertiary  = Color(0xFFAD84FF),
    error     = Color(0xFFEF9A9A)
)

@Composable
fun FocusGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography  = Typography(),
        content     = content
    )
}
