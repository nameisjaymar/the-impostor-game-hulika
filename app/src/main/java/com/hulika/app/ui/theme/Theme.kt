package com.hulika.app.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonLight,
    onPrimary = LightSurface,
    primaryContainer = CrimsonDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldYellow,
    onSecondary = DarkBackground,
    secondaryContainer = GoldDark,
    onSecondaryContainer = GoldLight,
    tertiary = RoyalBlueLight,
    onTertiary = LightSurface,
    tertiaryContainer = RoyalBlueDark,
    background = DarkBackground,
    onBackground = LightSurface,
    surface = DarkSurface,
    onSurface = LightSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = LightSurfaceVariant,
    error = CrimsonLight
)

private val LightColorScheme = lightColorScheme(
    primary = CrimsonRed,
    onPrimary = LightSurface,
    primaryContainer = CrimsonLight,
    onPrimaryContainer = CrimsonDark,
    secondary = GoldDark,
    onSecondary = LightSurface,
    secondaryContainer = GoldLight,
    onSecondaryContainer = GoldDark,
    tertiary = RoyalBlue,
    onTertiary = LightSurface,
    tertiaryContainer = RoyalBlueLight,
    background = LightBackground,
    onBackground = DarkBackground,
    surface = LightSurface,
    onSurface = DarkBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = DarkSurfaceVariant,
    error = CrimsonRed
)

@Composable
fun HuliKaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HuliKaTypography,
        content = content
    )
}
