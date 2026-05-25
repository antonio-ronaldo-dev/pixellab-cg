package com.pixellabcg.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val label: String) {
    System("Sistema"),
    Light("Claro"),
    Dark("Escuro")
}

private val DarkScheme = darkColorScheme(
    primary = CyanGlow,
    secondary = VioletGlow,
    tertiary = ElectricBlue,
    background = DeepNavy,
    surface = Color(0xFF111827),
    surfaceVariant = Color(0xFF1E293B),
    outline = Color(0xFF475569),
    onPrimary = Color(0xFF031018),
    onSecondary = Color.White,
    onBackground = SoftWhite,
    onSurface = SoftWhite
)

private val LightScheme = lightColorScheme(
    primary = ElectricBlue,
    secondary = VioletGlow,
    tertiary = CyanGlow,
    background = LightBlueBg,
    surface = Color.White,
    surfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0xFFCBD5E1),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = SlateText,
    onSurface = SlateText
)

@Composable
fun PixelLabTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography,
        content = content
    )
}
