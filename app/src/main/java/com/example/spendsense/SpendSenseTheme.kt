package com.example.spendsense.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/* -------------------------------------------------------
   🎨 COLOR DEFINITIONS
------------------------------------------------------- */

// 💜 Light Purple Theme (Default)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7E57C2),          // Purple
    onPrimary = Color.White,

    secondary = Color(0xFFB39DDB),        // Soft lavender
    onSecondary = Color.Black,

    background = Color(0xFFF3E5F5),       // 🌸 Light purple background
    onBackground = Color.Black,

    surface = Color(0xFFF3E5F5),
    onSurface = Color.Black,

    error = Color(0xFFD32F2F),
    onError = Color.White
)

// 🌙 Dark Theme (optional – safe fallback)
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD1C4E9),
    onPrimary = Color.Black,

    secondary = Color(0xFF9575CD),
    onSecondary = Color.White,

    background = Color(0xFF1C1B1F),
    onBackground = Color.White,

    surface = Color(0xFF1C1B1F),
    onSurface = Color.White,

    error = Color(0xFFCF6679),
    onError = Color.Black
)

/* -------------------------------------------------------
   🎨 APP THEME
------------------------------------------------------- */

@Composable
fun SpendSenseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
