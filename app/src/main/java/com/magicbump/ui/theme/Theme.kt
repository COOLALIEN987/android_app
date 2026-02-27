package com.magicbump.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF6EE7FF),
    secondary = Color(0xFF8B5CF6),
    background = Color(0xFF070B18),
    surface = Color(0xFF111827)
)

@Composable
fun MagicBumpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
