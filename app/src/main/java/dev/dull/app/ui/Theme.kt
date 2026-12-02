package dev.dull.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Matte, low-contrast palette on purpose: nothing here should feel like a reward.
private val DarkColors = darkColorScheme(
    background = Color(0xFF1B1D1F),
    onBackground = Color(0xFFDFE1DC),
    surface = Color(0xFF232629),
    onSurface = Color(0xFFDFE1DC),
    surfaceVariant = Color(0xFF2C3A38),
    onSurfaceVariant = Color(0xFF9AA09F),
    primary = Color(0xFF8FB3AB),
    onPrimary = Color(0xFF1B1D1F),
    secondary = Color(0xFFD1B27A),
    secondaryContainer = Color(0xFF3A3226),
    onSecondaryContainer = Color(0xFFD1B27A),
    outline = Color(0xFF373B3E),
)

private val LightColors = lightColorScheme(
    background = Color(0xFFE6E7E3),
    onBackground = Color(0xFF23262A),
    surface = Color(0xFFF2F3F0),
    onSurface = Color(0xFF23262A),
    surfaceVariant = Color(0xFFD5DFDC),
    onSurfaceVariant = Color(0xFF666C71),
    primary = Color(0xFF4F6F6A),
    onPrimary = Color(0xFFF2F3F0),
    secondary = Color(0xFF7D5F26),
    secondaryContainer = Color(0xFFECE2CD),
    onSecondaryContainer = Color(0xFF7D5F26),
    outline = Color(0xFFC9CCC6),
)

@Composable
fun DullTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
