package com.example.hackthevault.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Color Scheme (Default - Vault Theme)
private val DarkColorScheme = darkColorScheme(
    primary = VaultGreen,
    onPrimary = VaultBackground,
    primaryContainer = VaultGreenDark,
    onPrimaryContainer = VaultTextPrimary,

    secondary = VaultCyan,
    onSecondary = VaultBackground,
    secondaryContainer = VaultSurfaceLight,
    onSecondaryContainer = VaultTextPrimary,

    tertiary = VaultOrange,
    onTertiary = VaultBackground,

    error = VaultRed,
    onError = VaultTextPrimary,
    errorContainer = VaultRedDark,
    onErrorContainer = VaultTextPrimary,

    background = VaultBackground,
    onBackground = VaultTextPrimary,

    surface = VaultSurface,
    onSurface = VaultTextPrimary,
    surfaceVariant = VaultSurfaceLight,
    onSurfaceVariant = VaultTextSecondary,

    outline = VaultSurfaceBorder
)

// Light Color Scheme (Optional - agar light mode chahiye)
private val LightColorScheme = lightColorScheme(
    primary = VaultGreenDark,
    onPrimary = VaultTextPrimary,
    secondary = VaultCyan,
    onSecondary = VaultBackground,
    background = VaultSurface,
    onBackground = VaultTextPrimary,
    surface = VaultSurfaceLight,
    onSurface = VaultTextPrimary
)

@Composable
fun HackTheVaultTheme(
    darkTheme: Boolean = true, // Default dark theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VaultTypography,
        content = content
    )
}