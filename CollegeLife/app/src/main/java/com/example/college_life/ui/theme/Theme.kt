package com.example.college_life.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = CLifeGreen,
    onPrimary = CLifeWhite,
    primaryContainer = CLifeGreenSoft,
    onPrimaryContainer = CLifeGreenDark,

    secondary = CLifeOrange,
    onSecondary = CLifeTextPrimary,
    secondaryContainer = CLifeOrangeSoft,
    onSecondaryContainer = CLifeOnOrangeSoft,

    // Tertiary reuses the accent so no stray default tones leak into the UI
    tertiary = CLifeOrange,
    onTertiary = CLifeTextPrimary,
    tertiaryContainer = CLifeOrangeSoft,
    onTertiaryContainer = CLifeOnOrangeSoft,

    background = CLifeCream,
    onBackground = CLifeTextPrimary,

    surface = CLifeSurface,
    onSurface = CLifeTextPrimary,
    surfaceVariant = CLifeGreenSoft,
    onSurfaceVariant = CLifeTextSecondary,
    surfaceTint = CLifeGreen,

    surfaceContainerLowest = CLifeWhite,
    surfaceContainerLow = CLifeSurface,
    surfaceContainer = CLifeSurface,
    surfaceContainerHigh = CLifeSurface,
    surfaceContainerHighest = CLifeSurfaceHighest,

    outline = CLifeTextSecondary,
    outlineVariant = CLifeDivider,

    error = CLifeError,
    onError = CLifeWhite,
    errorContainer = CLifeErrorSoft,
    onErrorContainer = CLifeOnErrorSoft,

    // Snackbars
    inverseSurface = CLifeGreenDark,
    inverseOnSurface = CLifeCream,
    inversePrimary = CLifeOrange
)

private val DarkColorScheme = darkColorScheme(
    primary = CLifeGreenSoft,
    onPrimary = CLifeGreenDark,
    primaryContainer = CLifeDarkGreenContainer,
    onPrimaryContainer = CLifeGreenSoft,

    secondary = CLifeOrange,
    onSecondary = CLifeDarkBackground,
    secondaryContainer = CLifeDarkOrangeContainer,
    onSecondaryContainer = CLifeOrangeSoft,

    tertiary = CLifeOrange,
    onTertiary = CLifeDarkBackground,
    tertiaryContainer = CLifeDarkOrangeContainer,
    onTertiaryContainer = CLifeOrangeSoft,

    background = CLifeDarkBackground,
    onBackground = CLifeWhite,

    surface = CLifeDarkSurface,
    onSurface = CLifeWhite,
    surfaceVariant = CLifeDarkSurfaceHigh,
    onSurfaceVariant = CLifeDarkTextSecondary,
    surfaceTint = CLifeGreenSoft,

    surfaceContainerLowest = CLifeDarkBackground,
    surfaceContainerLow = CLifeDarkSurface,
    surfaceContainer = CLifeDarkSurface,
    surfaceContainerHigh = CLifeDarkSurfaceHigh,
    surfaceContainerHighest = CLifeDarkSurfaceHighest,

    outline = CLifeDarkOutline,
    outlineVariant = CLifeDarkDivider,

    error = CLifeDarkError,
    onError = CLifeDarkBackground,
    errorContainer = CLifeDarkErrorContainer,
    onErrorContainer = CLifeErrorSoft,

    // Snackbars
    inverseSurface = CLifeCream,
    inverseOnSurface = CLifeTextPrimary,
    inversePrimary = CLifeGreen
)

/**
 * C-Life theme.
 *
 * Dynamic color is intentionally OFF so the app always keeps its own branding
 * instead of adopting the phone's wallpaper colors.
 */
@Composable
fun College_lifeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
