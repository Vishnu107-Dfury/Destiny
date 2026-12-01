package com.viznu.destiny.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DestinyLightColorScheme = lightColorScheme(
    primary = TerracottaPrimaryLight,
    onPrimary = OnTerracottaPrimaryLight,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = OnTerracottaContainerLight,
    secondary = OceanSecondaryLight,
    onSecondary = OnOceanSecondaryLight,
    secondaryContainer = OceanContainerLight,
    onSecondaryContainer = OnOceanContainerLight,
    tertiary = FinzoTertiaryLight,
    onTertiary = OnFinzoTertiaryLight,
    tertiaryContainer = FinzoTertiaryContainerLight,
    onTertiaryContainer = OnFinzoTertiaryContainerLight,
    background = SandBackgroundLight,
    onBackground = InkTextLight,
    surface = PureWhiteSurfaceLight,
    onSurface = InkTextLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = SecondaryInkLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineSandLight,
    outlineVariant = OutlineVariantSandLight,
    error = ErrorLight,
    onError = OnErrorLight
)

private val DestinyDarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = OnTerracottaPrimaryDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = OceanSecondaryDark,
    onSecondary = OnOceanSecondaryDark,
    secondaryContainer = OceanContainerDark,
    onSecondaryContainer = OnOceanContainerDark,
    tertiary = FinzoTertiaryDark,
    onTertiary = OnFinzoTertiaryDark,
    tertiaryContainer = FinzoTertiaryContainerDark,
    onTertiaryContainer = OnFinzoTertiaryContainerDark,
    background = SandBackgroundDark,
    onBackground = InkTextDark,
    surface = PureWhiteSurfaceDark,
    onSurface = InkTextDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = SecondaryInkDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineSandDark,
    outlineVariant = OutlineVariantSandDark,
    error = ErrorDark,
    onError = OnErrorDark
)

object DestinyThemeTokens {
    val extendedColors: DestinyExtendedColors
        @Composable get() = LocalDestinyExtendedColors.current
}

@Composable
fun DestinyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DestinyDarkColorScheme else DestinyLightColorScheme
    val extended = if (darkTheme) DarkDestinyExtendedColors else LightDestinyExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalDestinyExtendedColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = DestinyShapes,
            content = content
        )
    }
}
