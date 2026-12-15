package com.jace.budget.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = EmeraldDeep,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = MintSurface,
    secondary = EmeraldVibrant,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = InkLight,
    background = DarkBackground,
    onBackground = InkLight,
    surface = DarkSurface,
    onSurface = InkLight,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = InkLightMuted,
    outline = DarkBorder,
    error = Color(0xFFF87171)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintSurface,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldVibrant,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = InkDark,
    background = LightBackground,
    onBackground = InkDark,
    surface = LightSurface,
    onSurface = InkDark,
    surfaceVariant = MintSoft,
    onSurfaceVariant = InkMuted,
    outline = LightBorder,
    error = ExpenseRed
)

@Composable
fun BudgetTheme(
    darkThemePreference: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val isDark = when (darkThemePreference) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
