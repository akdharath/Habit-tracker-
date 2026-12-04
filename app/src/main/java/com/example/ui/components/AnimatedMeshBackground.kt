package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.ui.theme.LocalGlassPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Smoothly animated mesh gradient background that morphs organically across all built-in themes.
 * Automatically calibrates orb opacity based on orb luminance so vivid tones (#7DDED8, #FF8CD9,
 * #FFDC62) blend elegantly into deep bases (#041538) while keeping foreground typography effortless to read.
 */
@Composable
fun AnimatedMeshBackground(
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val baseColor by animateColorAsState(palette.meshBase, tween(550), label = "meshBase")
    val orb1Color by animateColorAsState(palette.meshOrbPrimary, tween(550), label = "orb1")
    val orb2Color by animateColorAsState(palette.meshOrbSecondary, tween(550), label = "orb2")
    val orb3Color by animateColorAsState(palette.meshOrbTertiary, tween(550), label = "orb3")
    val orb4Color by animateColorAsState(palette.meshOrbHighlight, tween(550), label = "orb4")

    val infiniteTransition = rememberInfiniteTransition(label = "meshDrift")
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase2"
    )

    fun calibratedAlpha(color: Color, defaultAlpha: Float): Float {
        return if (!palette.isLightFrosted && color.luminance() > 0.45f) {
            (defaultAlpha * 0.46f).coerceIn(0.22f, 0.36f)
        } else {
            defaultAlpha
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = baseColor)

        // Orb 1: Top-left sweeping glow pool
        val c1 = Offset(
            x = w * (0.16f + 0.14f * cos(phase1)),
            y = h * (0.11f + 0.07f * sin(phase1))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb1Color.copy(alpha = calibratedAlpha(orb1Color, 0.68f)), Color.Transparent),
                center = c1,
                radius = w * 0.96f
            ),
            radius = w * 0.96f,
            center = c1
        )

        // Orb 2: Upper-right accent aurora pool
        val c2 = Offset(
            x = w * (0.88f + 0.10f * sin(phase2)),
            y = h * (0.26f + 0.09f * cos(phase2))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb2Color.copy(alpha = calibratedAlpha(orb2Color, 0.62f)), Color.Transparent),
                center = c2,
                radius = w * 0.90f
            ),
            radius = w * 0.90f,
            center = c2
        )

        // Orb 3: Lower-left atmospheric swell
        val c3 = Offset(
            x = w * (0.20f + 0.13f * sin(phase1 + 1.4f)),
            y = h * (0.74f + 0.08f * cos(phase2))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb3Color.copy(alpha = calibratedAlpha(orb3Color, 0.58f)), Color.Transparent),
                center = c3,
                radius = w * 1.00f
            ),
            radius = w * 1.00f,
            center = c3
        )

        // Orb 4: Bottom-right luminous highlight pool
        val c4 = Offset(
            x = w * (0.84f + 0.10f * cos(phase2 + 2.1f)),
            y = h * (0.86f + 0.06f * sin(phase1))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb4Color.copy(alpha = calibratedAlpha(orb4Color, 0.50f)), Color.Transparent),
                center = c4,
                radius = w * 0.84f
            ),
            radius = w * 0.84f,
            center = c4
        )
    }
}
