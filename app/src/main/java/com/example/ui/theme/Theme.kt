package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun AppTheme(
    themePreset: AppThemePreset = AppThemePreset.PURPLE,
    darkModePreference: DarkModePreference = DarkModePreference.LIGHT,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (darkModePreference) {
        DarkModePreference.SYSTEM -> isSystemDark
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = themePreset.primaryDark,
            onPrimary = Color.Black,
            primaryContainer = themePreset.primaryContainerDark,
            onPrimaryContainer = Color.White,
            secondary = themePreset.secondaryLight,
            tertiary = WarningOrange,
            background = Color(0xFF141218),
            surface = Color(0xFF141218),
            surfaceContainer = Color(0xFF1D1B20),
            surfaceVariant = Color(0xFF2B2930),
            onSurface = Color(0xFFE6E1E5),
            onSurfaceVariant = Color(0xFFCAC4D0),
            outline = Color(0xFF49454F)
        )
    } else {
        lightColorScheme(
            primary = themePreset.primaryLight,
            onPrimary = Color.White,
            primaryContainer = themePreset.primaryContainerLight,
            onPrimaryContainer = themePreset.onPrimaryContainerLight,
            secondary = themePreset.secondaryLight,
            tertiary = WarningOrange,
            background = themePreset.surfaceLight,
            surface = themePreset.surfaceLight,
            surfaceContainer = Color.White,
            surfaceVariant = themePreset.surfaceVariantLight,
            onSurface = Color(0xFF1C1B1F),
            onSurfaceVariant = Color(0xFF49454F),
            outline = themePreset.outlineLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
