package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyberColorScheme = darkColorScheme(
    primary = CyberCyan,
    primaryContainer = Color(0x3300F0FF),
    secondary = CyberPurple,
    secondaryContainer = Color(0x339D0DFE),
    tertiary = CyberOrange,
    background = CyberBlack,
    surface = CyberDarkCard,
    error = CyberPink,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = CyberTextPrimary,
    onSurface = CyberTextPrimary,
    outline = CyberBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for AlfaStreak futuristic vibe
    dynamicColor: Boolean = false, // Disable dynamic colors to keep neon glow scheme intact
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CyberColorScheme,
        typography = Typography,
        content = content
    )
}
