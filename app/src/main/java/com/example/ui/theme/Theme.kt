package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.AppAccentTheme
import com.example.model.TextScaleOption

private fun buildLightColorScheme(accent: AppAccentTheme): ColorScheme = when (accent) {
    AppAccentTheme.TURQUOISE -> lightColorScheme(
        primary = TealPrimary,
        onPrimary = TealOnPrimary,
        primaryContainer = TealPrimaryContainer,
        onPrimaryContainer = TealOnPrimaryContainer,
        secondary = SaffronSecondary,
        onSecondary = SaffronOnSecondary,
        secondaryContainer = SaffronSecondaryContainer,
        onSecondaryContainer = SaffronOnSecondaryContainer,
        tertiary = LapisTertiary,
        onTertiary = LapisOnTertiary,
        tertiaryContainer = LapisTertiaryContainer,
        onTertiaryContainer = LapisOnTertiaryContainer,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceContainer,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLow = LightSurfaceContainerLow,
        surfaceContainer = LightSurfaceContainer,
        surfaceContainerHigh = LightSurfaceContainerHigh,
        surfaceContainerHighest = LightSurfaceContainerHighest,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        error = ErrorCoral,
        onError = Color.White,
        errorContainer = ErrorContainerLight,
        onErrorContainer = Color(0xFF410002),
    )
    AppAccentTheme.SAPPHIRE -> buildLightColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFF284EA3),
        primaryContainer = Color(0xFFDCE5FF),
        onPrimaryContainer = Color(0xFF071B4D),
        secondary = Color(0xFF0E7B82),
        secondaryContainer = Color(0xFFCAEFF2),
        onSecondaryContainer = Color(0xFF023134),
        background = Color(0xFFF3F6FB),
        surface = Color(0xFFF8FAFE),
    )
    AppAccentTheme.AMBER -> buildLightColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFFB36312),
        primaryContainer = Color(0xFFFFE4C4),
        onPrimaryContainer = Color(0xFF3A1D00),
        secondary = Color(0xFF0B6E75),
        secondaryContainer = Color(0xFFCAF0F3),
        onSecondaryContainer = Color(0xFF032D30),
        background = Color(0xFFFBF7F2),
        surface = Color(0xFFFFFCF8),
    )
    AppAccentTheme.EMERALD -> buildLightColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFF147052),
        primaryContainer = Color(0xFFC8F0E0),
        onPrimaryContainer = Color(0xFF023021),
        secondary = Color(0xFFC2781F),
        secondaryContainer = Color(0xFFFFE7C8),
        onSecondaryContainer = Color(0xFF3E2200),
        background = Color(0xFFF2F8F5),
        surface = Color(0xFFF8FCFA),
    )
}

private fun buildDarkColorScheme(accent: AppAccentTheme): ColorScheme = when (accent) {
    AppAccentTheme.TURQUOISE -> darkColorScheme(
        primary = DarkTealPrimary,
        onPrimary = DarkTealOnPrimary,
        primaryContainer = DarkTealPrimaryContainer,
        onPrimaryContainer = DarkTealOnPrimaryContainer,
        secondary = DarkSaffronSecondary,
        onSecondary = DarkSaffronOnSecondary,
        secondaryContainer = DarkSaffronSecondaryContainer,
        onSecondaryContainer = DarkSaffronOnSecondaryContainer,
        tertiary = DarkLapisTertiary,
        onTertiary = DarkLapisOnTertiary,
        tertiaryContainer = DarkLapisTertiaryContainer,
        onTertiaryContainer = DarkLapisOnTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceContainer,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLow = DarkSurfaceContainerLow,
        surfaceContainer = DarkSurfaceContainer,
        surfaceContainerHigh = DarkSurfaceContainerHigh,
        surfaceContainerHighest = DarkSurfaceContainerHighest,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        error = Color(0xFFFF8989),
        onError = Color(0xFF690005),
        errorContainer = ErrorContainerDark,
        onErrorContainer = Color(0xFFFFDAD6),
    )
    AppAccentTheme.SAPPHIRE -> buildDarkColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFF94B4FF),
        onPrimary = Color(0xFF082461),
        primaryContainer = Color(0xFF1A3778),
        onPrimaryContainer = Color(0xFFDCE5FF),
        secondary = Color(0xFF64E2E8),
        background = Color(0xFF0B101C),
        surface = Color(0xFF101726),
    )
    AppAccentTheme.AMBER -> buildDarkColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFFF6B768),
        onPrimary = Color(0xFF472500),
        primaryContainer = Color(0xFF6B3900),
        onPrimaryContainer = Color(0xFFFFE4C4),
        secondary = Color(0xFF56D4DD),
        background = Color(0xFF17120D),
        surface = Color(0xFF1E1711),
    )
    AppAccentTheme.EMERALD -> buildDarkColorScheme(AppAccentTheme.TURQUOISE).copy(
        primary = Color(0xFF63D9AE),
        onPrimary = Color(0xFF003824),
        primaryContainer = Color(0xFF005237),
        onPrimaryContainer = Color(0xFFC8F0E0),
        secondary = Color(0xFFF4B662),
        background = Color(0xFF0B1612),
        surface = Color(0xFF0F1F1A),
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PersianSignTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentTheme: AppAccentTheme = AppAccentTheme.TURQUOISE,
    textScale: TextScaleOption = TextScaleOption.NORMAL,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) buildDarkColorScheme(accentTheme) else buildLightColorScheme(accentTheme)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * textScale.factor).coerceIn(0.8f, 1.5f),
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
