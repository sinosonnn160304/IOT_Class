package com.example.healthtracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Premium Smart Home Dark Color Scheme
 * Dark navy blue with mint accents - matching original design
 */
private val SmartHomeDarkColorScheme = darkColorScheme(
    // Primary - Soft Mint
    primary = PrimaryMint,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryMintDark,
    onPrimaryContainer = OnPrimaryLight,

    // Secondary - Soft Cyan
    secondary = AccentCyan,
    onSecondary = OnPrimaryLight,
    secondaryContainer = AccentSky,
    onSecondaryContainer = OnPrimaryLight,

    // Tertiary - Soft Lavender
    tertiary = AccentLavender,
    onTertiary = OnPrimaryLight,
    tertiaryContainer = AccentLavender,
    onTertiaryContainer = OnPrimaryLight,

    // Background - Dark Navy
    background = BackgroundGradientTop,
    onBackground = TextPrimary,

    // Surface - Dark
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = CardBackground,

    // Error - Soft Red
    error = ErrorSoft,
    onError = TextOnDark,

    // Outline
    outline = CardBorder,
    outlineVariant = UnselectedBorder,

    // Inverse
    inverseSurface = TextPrimary,
    inverseOnSurface = BackgroundGradientTop,
    inversePrimary = PrimaryMintLight
)

/**
 * Light color scheme (optional)
 */
private val SmartHomeLightColorScheme = lightColorScheme(
    primary = PrimaryMint,
    onPrimary = OnPrimaryLight,
    secondary = AccentCyan,
    tertiary = AccentLavender,
    background = Color(0xFFE8EDF2),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1E2D3D),
    onSurface = Color(0xFF1E2D3D)
)

@Composable
fun SmartLedTheme(
    darkTheme: Boolean = true,  // Use DARK theme by default (matching original design)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SmartHomeDarkColorScheme
        else -> SmartHomeLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Dark status bar for dark theme
            window.statusBarColor = BackgroundGradientTop.toArgb()
            window.navigationBarColor = BackgroundGradientBottom.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}