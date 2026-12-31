package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioBrand,
    onPrimary = StudioSurface,
    primaryContainer = StudioBrandSoft,
    onPrimaryContainer = StudioInk,
    secondary = StudioInk,
    onSecondary = StudioSurface,
    secondaryContainer = StudioSurfaceAlt,
    onSecondaryContainer = StudioInk,
    tertiary = StudioSuccess,
    onTertiary = StudioSurface,
    tertiaryContainer = StudioSuccessBg,
    onTertiaryContainer = StudioSuccess,
    background = StudioCanvas,
    onBackground = StudioInk,
    surface = StudioSurface,
    onSurface = StudioInk,
    surfaceVariant = StudioCanvas,
    onSurfaceVariant = StudioMuted,
    outline = StudioBorder,
    outlineVariant = StudioBorder,
    error = StudioError,
    onError = StudioSurface,
    errorContainer = StudioErrorBg,
    onErrorContainer = StudioError,
)

@Composable
fun ReelCraftTheme(
    useIndicFont: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StudioLightColorScheme,
        typography = if (useIndicFont) IndicSafeTypography else ReelCraftTypography,
        content = content,
    )
}
