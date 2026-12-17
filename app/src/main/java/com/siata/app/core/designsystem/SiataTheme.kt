package com.siata.app.core.designsystem

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.siata.app.core.datastore.FlightViewMode
import com.siata.app.core.datastore.UserPreferences

val LocalSiataColors = staticCompositionLocalOf { DarkMetalPalette }
val LocalSiataMetrics = staticCompositionLocalOf { CompactMetrics }
val LocalSiataAnimationsEnabled = staticCompositionLocalOf { true }
val LocalSiataThemeMode = staticCompositionLocalOf { SiataThemeMode.DARK_METAL }
val LocalSiataWindowInfo = staticCompositionLocalOf {
    windowInfoFromDp(widthDp = 412.dp, heightDp = 915.dp)
}
val LocalSiataPreferences = staticCompositionLocalOf { UserPreferences() }

object SiataTheme {
    val colors: SiataColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataColors.current

    val metrics: SiataMetrics
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataMetrics.current

    val animationsEnabled: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataAnimationsEnabled.current

    val mode: SiataThemeMode
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataThemeMode.current

    val windowInfo: SiataWindowInfo
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataWindowInfo.current

    val windowSize: SiataWindowSize
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataWindowInfo.current.sizeClass

    val preferences: UserPreferences
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataPreferences.current

    val useSiataWebColors: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataPreferences.current.useSiataWebColors

    val compactFilterBox: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataPreferences.current.compactFilterBox

    val showKpiStrip: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataPreferences.current.showKpiStrip

    val flightViewMode: FlightViewMode
        @Composable
        @ReadOnlyComposable
        get() = LocalSiataPreferences.current.flightViewMode
}

@Composable
fun SiataTheme(
    themeMode: SiataThemeMode,
    compactMode: Boolean = true,
    animationsEnabled: Boolean = true,
    windowInfo: SiataWindowInfo? = null,
    preferences: UserPreferences = UserPreferences(
        themeMode = themeMode,
        compactMode = compactMode,
        animationsEnabled = animationsEnabled,
    ),
    content: @Composable () -> Unit,
) {
    val config = LocalConfiguration.current
    val resolvedWindowInfo = windowInfo ?: windowInfoFromDp(
        widthDp = config.screenWidthDp.dp,
        heightDp = config.screenHeightDp.dp,
    )

    val animatedColors = animateSiataColors(
        target = paletteFor(themeMode),
        animationsEnabled = animationsEnabled,
    )
    val metrics = if (compactMode) CompactMetrics else StandardMetrics

    val m3Scheme = if (animatedColors.isLight) {
        lightColorScheme(
            primary = animatedColors.accent,
            onPrimary = animatedColors.onAccent,
            secondary = animatedColors.secondaryAccent,
            background = animatedColors.background,
            onBackground = animatedColors.textPrimary,
            surface = animatedColors.surface,
            onSurface = animatedColors.textPrimary,
            surfaceVariant = animatedColors.surfaceElevated,
            onSurfaceVariant = animatedColors.textSecondary,
            outline = animatedColors.border,
            error = animatedColors.statusDanger,
        )
    } else {
        darkColorScheme(
            primary = animatedColors.accent,
            onPrimary = animatedColors.onAccent,
            secondary = animatedColors.secondaryAccent,
            background = animatedColors.background,
            onBackground = animatedColors.textPrimary,
            surface = animatedColors.surface,
            onSurface = animatedColors.textPrimary,
            surfaceVariant = animatedColors.surfaceElevated,
            onSurfaceVariant = animatedColors.textSecondary,
            outline = animatedColors.border,
            error = animatedColors.statusDanger,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = animatedColors.isLight
            controller.isAppearanceLightNavigationBars = animatedColors.isLight
        }
    }

    CompositionLocalProvider(
        LocalSiataColors provides animatedColors,
        LocalSiataMetrics provides metrics,
        LocalSiataAnimationsEnabled provides animationsEnabled,
        LocalSiataThemeMode provides themeMode,
        LocalSiataWindowInfo provides resolvedWindowInfo,
        LocalSiataPreferences provides preferences,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = SiataTypography,
            content = content,
        )
    }
}
