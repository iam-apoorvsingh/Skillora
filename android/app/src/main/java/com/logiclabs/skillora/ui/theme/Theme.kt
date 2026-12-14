package com.logiclabs.skillora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SkilloraDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00BFFF),
    onPrimary = Color(0xFF020813),
    secondary = Color(0xFF00C49F),
    background = Color(0xFF020813),
    surface = Color(0xFF051527),
    onBackground = Color(0xFFF0F8FF),
    onSurface = Color(0xFFF0F8FF)
)

@Composable
fun SkilloraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkilloraDarkColorScheme,
        content = content
    )
}
