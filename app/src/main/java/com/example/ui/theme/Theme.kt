package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalGlassPalette = staticCompositionLocalOf { PrismMixGlassPalette }

private fun buildColorScheme(palette: GlassPalette): ColorScheme {
    return if (palette.isLightFrosted) {
        lightColorScheme(
            primary = palette.chartGlowStart,
            onPrimary = palette.onAccentPrimary,
            secondary = palette.chartGlowEnd,
            onSecondary = palette.onAccentPrimary,
            background = palette.meshBase,
            onBackground = palette.textPrimary,
            surface = palette.sheetBackground,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.pillFill,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderBottomRight,
            error = palette.dangerTint
        )
    } else {
        darkColorScheme(
            primary = palette.chartGlowStart,
            onPrimary = palette.onAccentPrimary,
            secondary = palette.chartGlowEnd,
            onSecondary = palette.onAccentPrimary,
            background = palette.meshBase,
            onBackground = palette.textPrimary,
            surface = palette.sheetBackground,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.pillFill,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderTopLeft,
            error = palette.dangerTint
        )
    }
}

val LuminaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LuminaTheme(
    themeId: AppThemeId = AppThemeId.PRISM_MIX,
    content: @Composable () -> Unit
) {
    val palette = paletteForTheme(themeId)
    val colorScheme = buildColorScheme(palette)

    CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LuminaTypography,
            shapes = LuminaShapes,
            content = content
        )
    }
}
