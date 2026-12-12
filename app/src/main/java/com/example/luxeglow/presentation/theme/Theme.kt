package com.example.luxeglow.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LuxeGlowColors = lightColorScheme(
    primary = Color(0xFF9C2D56),          // Deep Rose
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF3E001D),
    secondary = Color(0xFF6B4E71),        // Soft Plum
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3DAFF),
    onSecondaryContainer = Color(0xFF250E2B),
    background = Color(0xFFFFF8F8),       // Warm Cream
    onBackground = Color(0xFF201A1B),
    surface = Color.White,
    onSurface = Color(0xFF201A1B),
    surfaceVariant = Color(0xFFF5E6EA),
    onSurfaceVariant = Color(0xFF524347),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

@Composable
fun LuxeGlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuxeGlowColors,
        content = content
    )
}
