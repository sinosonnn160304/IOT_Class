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
 * Material 3 Dark Color Scheme for Smart LED App
 * Unified design with soft mint primary and dark gradient background
 */
private val SmartLedDarkColorScheme = darkColorScheme(
    // Primary - Soft Mint/Green
    primary = PrimaryMint,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryMintDark,
    onPrimaryContainer = OnPrimaryDark,
    
    // Secondary - Accent Cyan
    secondary = AccentCyan,
    onSecondary = OnPrimaryDark,
    secondaryContainer = AccentBlue,
    onSecondaryContainer = OnPrimaryDark,
    
    // Tertiary - Accent Purple
    tertiary = AccentPurple,
    onTertiary = OnSurfaceWhite,
    tertiaryContainer = AccentPurple,
    onTertiaryContainer = OnSurfaceWhite,
    
    // Background - Will be overridden by gradient
    background = BackgroundGradientTop,
    onBackground = OnSurfaceWhite,
    
    // Surface - Dark bluish-gray
    surface = SurfaceDark,
    onSurface = OnSurfaceWhite,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceGray,
    surfaceContainer = SurfaceContainerDark,
    
    // Error
    error = ErrorRed,
    onError = OnSurfaceWhite,
    
    // Outline
    outline = OnSurfaceDim,
    outlineVariant = OnSurfaceGray
)

/**
 * Light color scheme (optional, app is primarily dark)
 */
private val SmartLedLightColorScheme = lightColorScheme(
    primary = PrimaryMintDark,
    onPrimary = OnPrimaryDark,
    secondary = AccentCyan,
    tertiary = AccentPurple
)

@Composable
fun SmartLedTheme(
    darkTheme: Boolean = true,  // Force dark theme by default
    dynamicColor: Boolean = false,  // Disable dynamic color to maintain consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SmartLedDarkColorScheme
        else -> SmartLedLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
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