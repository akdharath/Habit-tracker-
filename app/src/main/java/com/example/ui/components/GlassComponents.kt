package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalGlassPalette

/**
 * Clean, crisp Glassmorphism surface with subtle directional frosted fill
 * and razor-thin luminous 1.dp specular rim border—no blocky drop-shadow bleed.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    accentGlow: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalGlassPalette.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val fillTop = if (elevated) palette.cardElevatedFillTop else palette.cardFillTop
    val fillBottom = if (elevated) palette.cardElevatedFillBottom else palette.cardFillBottom

    val borderBrush = if (accentGlow != null) {
        Brush.linearGradient(
            colors = listOf(
                accentGlow.copy(alpha = if (palette.isLightFrosted) 0.42f else 0.38f),
                palette.borderTopLeft.copy(alpha = 0.45f),
                palette.borderBottomRight
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                palette.borderTopLeft,
                palette.borderBottomRight
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(fillTop, fillBottom),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .then(
                if (accentGlow != null) {
                    Modifier.background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentGlow.copy(alpha = if (palette.isLightFrosted) 0.08f else 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(0f, 0f),
                            radius = 480f
                        )
                    )
                } else {
                    Modifier
                }
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    accentColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalGlassPalette.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = if (accentColor != null) {
                        listOf(accentColor.copy(alpha = 0.24f), accentColor.copy(alpha = 0.10f))
                    } else {
                        listOf(palette.cardElevatedFillTop, palette.cardFillBottom)
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        accentColor?.copy(alpha = 0.45f) ?: palette.borderTopLeft,
                        palette.borderBottomRight
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun <T> GlassSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val palette = LocalGlassPalette.current
    val outerShape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .clip(outerShape)
            .background(palette.pillFill)
            .border(0.8.dp, palette.divider, outerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val itemShape = RoundedCornerShape(11.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(
                        if (isSelected) {
                            Brush.horizontalGradient(
                                listOf(
                                    palette.chartGlowStart.copy(alpha = if (palette.isLightFrosted) 0.18f else 0.30f),
                                    palette.chartGlowEnd.copy(alpha = if (palette.isLightFrosted) 0.14f else 0.22f)
                                )
                            )
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { onSelect(value) }
                    .testTag("${testTagPrefix}_${label.lowercase()}")
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) palette.textPrimary else palette.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
