package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PolishColorScheme = lightColorScheme(
    primary = PolishPrimary,
    onPrimary = Color.White,
    secondary = PolishSecondary,
    onSecondary = Color.White,
    background = PolishBg,
    onBackground = PolishOnBg,
    surface = PolishSurface,
    onSurface = PolishOnBg,
    surfaceVariant = PolishSurfaceVariant,
    onSurfaceVariant = PolishSecondary,
    outline = PolishBorder,
    error = CosmicError,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Set default darkTheme to false for Professional Polish light theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PolishColorScheme,
        typography = Typography,
        content = content
    )
}
