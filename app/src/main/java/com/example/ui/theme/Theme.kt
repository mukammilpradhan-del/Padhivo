package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GoldDarkColorScheme = darkColorScheme(
    primary = GoldenYellow,
    onPrimary = DeepBlack,
    primaryContainer = CardCharcoal,
    onPrimaryContainer = GoldenYellow,
    secondary = GoldAccent,
    onSecondary = DeepBlack,
    background = DeepBlack,
    onBackground = TextPrimary,
    surface = DarkCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCharcoal,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = Color.White
)

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightAccent,
    onPrimary = Color.White,
    primaryContainer = MidnightSurface,
    onPrimaryContainer = MidnightAccent,
    secondary = MidnightAccent,
    onSecondary = Color.White,
    background = MidnightBlack,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = Color.White
)

private val MinimalColorScheme = darkColorScheme(
    primary = MinimalAccent,
    onPrimary = MinimalBlack,
    primaryContainer = MinimalSurface,
    onPrimaryContainer = MinimalAccent,
    secondary = MinimalAccent,
    onSecondary = MinimalBlack,
    background = MinimalBlack,
    onBackground = TextPrimary,
    surface = MinimalSurface,
    onSurface = TextPrimary,
    surfaceVariant = MinimalSurface,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun ReGainTheme(
    themeMode: String = "gold",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        "midnight" -> MidnightColorScheme
        "minimal" -> MinimalColorScheme
        else -> GoldDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
