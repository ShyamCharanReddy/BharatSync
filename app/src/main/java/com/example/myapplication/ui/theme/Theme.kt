package com.example.myapplication.ui.theme

import android.app.Activity
import android.os.Build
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

private val BharatSyncDarkColorScheme = darkColorScheme(
    primary = Saffron,
    onPrimary = Color.White,
    primaryContainer = SaffronDark,
    onPrimaryContainer = Ivory,
    secondary = IndiaGreen,
    onSecondary = Color.White,
    secondaryContainer = IndiaGreenDark,
    onSecondaryContainer = Ivory,
    tertiary = Gold,
    onTertiary = NavyBlue,
    tertiaryContainer = GoldDark,
    onTertiaryContainer = Ivory,
    background = NavyBlue,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    error = ErrorRed,
    onError = Color.White
)

private val BharatSyncLightColorScheme = lightColorScheme(
    primary = SaffronDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0D0),
    onPrimaryContainer = SaffronDark,
    secondary = IndiaGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB8F0D6),
    onSecondaryContainer = IndiaGreenDark,
    tertiary = GoldDark,
    onTertiary = Color.White,
    background = Color(0xFFFFF8F0),
    onBackground = NavyBlue,
    surface = Color(0xFFFFFFFF),
    onSurface = NavyBlue,
    surfaceVariant = Color(0xFFF5EDE3),
    onSurfaceVariant = Color(0xFF4A3728),
    outline = Color(0xFF8E7060),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BharatSyncDarkColorScheme else BharatSyncLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) NavyBlue.toArgb() else SaffronDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}