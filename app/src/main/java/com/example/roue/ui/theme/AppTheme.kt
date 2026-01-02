package com.example.roue.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Schéma de couleurs orange pour l'application
 */
private val OrangeColorScheme = lightColorScheme(
    primary = Color(0xFFFF9800),
    secondary = Color(0xFFFF6F00),
    tertiary = Color(0xFFFFB74D),
    background = Color(0xFFFF9800),
    surface = Color(0xFFFFE0B2),
    error = Color(0xFFD32F2F),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    onError = Color.White
)

/**
 * Thème de l'application
 */
@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OrangeColorScheme,
        typography = Typography,
        content = content
    )
}


