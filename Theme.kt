package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberAccentGreen,
    background = CyberDarkBg,
    surface = CyberDarkSurface,
    surfaceVariant = CyberDarkSurfaceCard,
    error = CyberWarning,
    onPrimary = Color.White,
    onSecondary = Color(0xFF080B10),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = TechPrimary,
    secondary = TechSecondary,
    tertiary = TechAccentGreen,
    background = TechLightBg,
    surface = TechLightSurface,
    surfaceVariant = TechLightSurfaceCard,
    error = TechWarning,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
