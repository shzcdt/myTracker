package com.daygrid.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF216e39),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFa5f0b8),
    onPrimaryContainer = Color(0xFF002109),
    secondary = Color(0xFF516350),
    background = Color(0xFFfbfdf7),
    surface = Color(0xFFfbfdf7),
    surfaceVariant = Color(0xFFdde5d8),
    onSurfaceVariant = Color(0xFF414941),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF39d353),
    onPrimary = Color(0xFF00390e),
    primaryContainer = Color(0xFF196c2e),
    onPrimaryContainer = Color(0xFFa5f0b8),
    secondary = Color(0xFFb8ccb4),
    background = Color(0xFF101410),
    surface = Color(0xFF101410),
    surfaceVariant = Color(0xFF414941),
    onSurfaceVariant = Color(0xFFc1c9bd),
)

@Composable
fun DaygridTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
