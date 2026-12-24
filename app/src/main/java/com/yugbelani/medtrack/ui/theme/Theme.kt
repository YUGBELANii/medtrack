package com.yugbelani.medtrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MedTrackColors = darkColorScheme(
    primary = Color(0xFF8CC8B2),
    onPrimary = Color(0xFF062D23),
    secondary = Color(0xFFB5CFC5),
    background = Color(0xFF101714),
    surface = Color(0xFF17211D),
    surfaceVariant = Color(0xFF26332D),
    onBackground = Color(0xFFE5EEE9),
    onSurface = Color(0xFFE5EEE9),
    onSurfaceVariant = Color(0xFFB7C8BF)
)

@Composable
fun MedTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MedTrackColors,
        content = content
    )
}
