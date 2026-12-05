package com.nexusai.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NexusBlue = Color(0xFF4F7CFF)
val NexusCyan = Color(0xFF25D0C0)
val NexusDark = Color(0xFF0B1020)
val NexusSurface = Color(0xFF141A2E)

private val LightScheme = lightColorScheme(
    primary = NexusBlue,
    secondary = NexusCyan,
    background = Color(0xFFF5F7FF),
    surface = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = NexusBlue,
    secondary = NexusCyan,
    background = NexusDark,
    surface = NexusSurface,
)

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        content = content,
    )
}
