package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.ChartMode
import com.example.ui.viewmodel.ChartPoint
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ProgressChartCard(
    chartMode: ChartMode,
    points: List<ChartPoint>,
    currentStreak: Int,
    bestStreak: Int,
    avgRate: Float,
    onSelectMode: (ChartMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    var selectedIndex by remember(chartMode, points.size) {
        mutableIntStateOf((points.lastIndex).coerceAtLeast(0))
    }

    LaunchedEffect(points.size) {
        if (selectedIndex >= points.size && points.isNotEmpty()) {
            selectedIndex = points.lastIndex
        }
    }

    val activePoint = points.getOrNull(selectedIndex)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row: Title + Selected Point Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_consistency),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )

                if (activePoint != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.pillFill)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activePoint.subLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        Text(
                            text = "${(activePoint.ratio * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.chartGlowEnd
                        )
                    }
                }
            }

            // Clean Borderless Editorial Stat Row with Hairline Dividers (No Nested Boxes!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialStreakStat(
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = palette.streakFlame,
                    value = stringResource(R.string.days_unit, currentStreak),
                    label = stringResource(R.string.stat_current_streak),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.divider)
                )
                EditorialStreakStat(
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = palette.trophyGold,
                    value = stringResource(R.string.days_unit, bestStreak),
                    label = stringResource(R.string.stat_best_streak),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.divider)
                )
                EditorialStreakStat(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = palette.chartGlowEnd,
                    value = "${(avgRate * 100f).roundToInt()}%",
                    label = stringResource(R.string.stat_avg_rate),
                    modifier = Modifier.weight(1f)
                )
            }

            // Segmented Toggle: Trend / Weekly / Monthly
            GlassSegmentedControl(
                options = listOf(
                    ChartMode.TREND to stringResource(R.string.chart_mode_trend),
                    ChartMode.WEEKLY to stringResource(R.string.chart_mode_weekly),
                    ChartMode.MONTHLY to stringResource(R.string.chart_mode_monthly)
                ),
                selected = chartMode,
                onSelect = onSelectMode,
                modifier = Modifier.fillMaxWidth(),
                testTagPrefix = "chart_mode"
            )

            // Interactive Glowing Chart Surface
            AnimatedContent(
                targetState = chartMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "chartTransition"
            ) { mode ->
                if (points.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.daily_progress_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textTertiary
                        )
                    }
                } else if (mode == ChartMode.TREND) {
                    GlowingAreaLineChart(
                        points = points,
                        selectedIndex = selectedIndex,
                        onSelectIndex = { selectedIndex = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .testTag("glowing_area_chart")
                    )
                } else {
                    GlowingGlassBarChart(
                        points = points,
                        selectedIndex = selectedIndex,
                        onSelectIndex = { selectedIndex = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .testTag("glowing_bar_chart")
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorialStreakStat(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textTertiary,
            maxLines = 1
        )
    }
}

@Composable
private fun GlowingAreaLineChart(
    points: List<ChartPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.size <= 1) return@detectTapGestures
                        val padX = 16.dp.toPx()
                        val usableWidth = (size.width - padX * 2).coerceAtLeast(1f)
                        val stepX = usableWidth / (points.size - 1)
                        var closest = 0
                        var bestDist = Float.MAX_VALUE
                        points.indices.forEach { i ->
                            val px = padX + i * stepX
                            val d = abs(offset.x - px)
                            if (d < bestDist) {
                                bestDist = d
                                closest = i
                            }
                        }
                        onSelectIndex(closest)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padX = 16.dp.toPx()
                val padTop = 12.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val baseY = padTop + chartH

                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                listOf(0f, 0.5f, 1f).forEach { level ->
                    val y = baseY - chartH * level
                    drawLine(
                        color = palette.divider,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 0.8.dp.toPx(),
                        pathEffect = dash
                    )
                }

                val coords = points.mapIndexed { i, pt ->
                    val x = if (points.size == 1) padX + chartW / 2f else padX + (i.toFloat() / (points.size - 1)) * chartW
                    val y = baseY - (pt.ratio.coerceIn(0f, 1f) * chartH)
                    Offset(x, y)
                }

                if (coords.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, baseY)
                        lineTo(coords.first().x, baseY)
                        close()
                    }

                    // Soft vertical gradient area
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                palette.chartGlowStart.copy(alpha = if (palette.isLightFrosted) 0.22f else 0.28f),
                                palette.chartGlowEnd.copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            startY = padTop,
                            endY = baseY
                        )
                    )

                    // Subtle halo stroke
                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            listOf(
                                palette.chartGlowStart.copy(alpha = 0.22f),
                                palette.chartGlowEnd.copy(alpha = 0.22f)
                            )
                        ),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Crisp glowing line
                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            listOf(palette.chartGlowStart, palette.chartGlowEnd)
                        ),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                coords.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIndex
                    if (isSelected) {
                        drawLine(
                            color = palette.chartGlowEnd.copy(alpha = 0.35f),
                            start = Offset(pt.x, padTop),
                            end = Offset(pt.x, baseY),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawCircle(
                            color = palette.chartGlowEnd.copy(alpha = 0.22f),
                            radius = 9.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = palette.meshBase,
                            radius = 4.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = palette.chartGlowStart,
                            radius = 4.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    } else {
                        drawCircle(
                            color = palette.chartGlowStart.copy(alpha = 0.8f),
                            radius = 2.4.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) palette.textPrimary else palette.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GlowingGlassBarChart(
    points: List<ChartPoint>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.isEmpty()) return@detectTapGestures
                        val slotWidth = size.width.toFloat() / points.size
                        val tappedIdx = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                        onSelectIndex(tappedIdx)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val padTop = 12.dp.toPx()
                val padBottom = 8.dp.toPx()
                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val baseY = padTop + chartH
                val slotWidth = size.width / points.size
                val barWidth = (slotWidth * 0.42f).coerceAtMost(28.dp.toPx())
                val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                listOf(0.5f, 1f).forEach { lvl ->
                    val y = baseY - chartH * lvl
                    drawLine(
                        color = palette.divider,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.8.dp.toPx(),
                        pathEffect = dash
                    )
                }

                points.forEachIndexed { idx, pt ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    val isSelected = idx == selectedIndex

                    // Subtle frosted bar capsule track
                    drawRoundRect(
                        color = palette.pillFill,
                        topLeft = Offset(left, padTop),
                        size = Size(barWidth, chartH),
                        cornerRadius = radius
                    )

                    val barH = (chartH * pt.ratio.coerceIn(0f, 1f)).coerceAtLeast(if (pt.ratio > 0f) 10.dp.toPx() else 0f)
                    if (barH > 0f) {
                        val topY = baseY - barH
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = if (isSelected) {
                                    listOf(palette.chartGlowEnd, palette.chartGlowStart)
                                } else {
                                    listOf(
                                        palette.chartGlowStart.copy(alpha = 0.68f),
                                        palette.chartGlowStart.copy(alpha = 0.28f)
                                    )
                                },
                                startY = topY,
                                endY = baseY
                            ),
                            topLeft = Offset(left, topY),
                            size = Size(barWidth, barH),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) palette.textPrimary else palette.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
            }
        }
    }
}
