package com.openu60.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppColors = staticCompositionLocalOf { LightAppColorTokens }

/** `AppTheme.colors.surfaceHero` etc. — the Figma design tokens for the current light/dark mode. */
object AppTheme {
    val colors: AppColorTokens
        @Composable get() = LocalAppColors.current
}

/**
 * App-wide theme built from the Figma design tokens ([LightAppColorTokens] / [DarkAppColorTokens])
 * and typography ([AppTypography]). Wraps [MaterialTheme] so every screen — not just Dashboard —
 * picks up the Figma palette and the Cairo/Inter fonts through the normal `MaterialTheme.colorScheme`
 * / `MaterialTheme.typography` APIs; screens that need an exact Figma value not covered by a
 * standard Material3 color role (e.g. the hero card background, the chart bar colors) read it from
 * [AppTheme.colors] instead.
 */
@Composable
fun OpenU60Theme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val tokens = if (darkTheme) DarkAppColorTokens else LightAppColorTokens

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.textAccent,
            onPrimary = tokens.textOnAction,
            primaryContainer = tokens.surfaceAccent,
            onPrimaryContainer = tokens.textAccent,
            secondary = tokens.textHeroAccent,
            background = tokens.backgroundCanvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surfaceCard,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceCard,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderSubtle,
            error = tokens.dangerHeading,
            onError = tokens.textOnAction,
            errorContainer = tokens.dangerSurface,
            onErrorContainer = tokens.dangerHeading,
        )
    } else {
        lightColorScheme(
            primary = tokens.textAccent,
            onPrimary = tokens.textOnAction,
            primaryContainer = tokens.surfaceAccent,
            onPrimaryContainer = tokens.textAccent,
            secondary = tokens.textHeroAccent,
            background = tokens.backgroundCanvas,
            onBackground = tokens.textPrimary,
            surface = tokens.surfaceCard,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.backgroundCanvas,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderSubtle,
            error = tokens.dangerHeading,
            onError = tokens.textOnAction,
            errorContainer = tokens.dangerSurface,
            onErrorContainer = tokens.dangerHeading,
        )
    }

    CompositionLocalProvider(LocalAppColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
