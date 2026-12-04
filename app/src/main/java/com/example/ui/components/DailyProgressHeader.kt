package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateUtils
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.DayStripItem
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DailyProgressHeader(
    todayEpochDay: Long,
    selectedEpochDay: Long,
    completedCount: Int,
    scheduledCount: Int,
    completionRatio: Float,
    currentStreak: Int,
    calendarStrip: List<DayStripItem>,
    onOpenThemePicker: () -> Unit,
    onSelectDay: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val hour = DateUtils.currentHourOfDay()
    val greeting = when {
        hour < 12 -> stringResource(R.string.greeting_morning)
        hour < 17 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }
    val isViewingToday = selectedEpochDay == todayEpochDay
    val isPerfectDay = scheduledCount > 0 && completedCount == scheduledCount

    val motivationText = when {
        scheduledCount == 0 -> stringResource(R.string.daily_progress_empty)
        isPerfectDay -> stringResource(R.string.daily_progress_all_done)
        completedCount == 0 && isViewingToday -> stringResource(R.string.daily_progress_start_one)
        scheduledCount - completedCount == 1 && isViewingToday -> stringResource(R.string.daily_progress_one_left)
        isViewingToday -> stringResource(R.string.daily_progress_in_flow, completedCount, scheduledCount)
        else -> stringResource(R.string.daily_progress_summary, completedCount, scheduledCount)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Minimal Greeting Header + Theme Studio Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = DateUtils.formatFullDate(todayEpochDay),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
            }

            ThemeTriggerPill(
                onClick = onOpenThemePicker,
                modifier = Modifier.testTag("theme_picker_button")
            )
        }

        // Hero Daily Momentum Frosted Card with Goal-Gradient & 100% Celebration Shimmer
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            elevated = true,
            accentGlow = if (isPerfectDay) palette.chartGlowStart else null,
            contentPadding = PaddingValues(20.dp)
        ) {
            // Subtle floating celebration sparkles when day reaches 100%
            if (isPerfectDay) {
                PerfectDaySparkleLayer(
                    modifier = Modifier.matchParentSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                CompletionRing(
                    ratio = completionRatio,
                    isPerfect = isPerfectDay,
                    modifier = Modifier.size(80.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isViewingToday) {
                                stringResource(R.string.daily_progress_title)
                            } else {
                                stringResource(
                                    R.string.viewing_past_day,
                                    DateUtils.formatShortDate(selectedEpochDay)
                                )
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )

                        if (!isViewingToday) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.pillActiveFill)
                                    .clickable(onClick = onJumpToToday)
                                    .testTag("jump_today_button")
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = null,
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.nav_today),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        } else if (currentStreak > 0) {
                            // Streak Loss-Aversion Retention Pill right in Hero Card
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.pillFill)
                                    .border(0.6.dp, palette.divider, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = palette.streakFlame,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = stringResource(R.string.hero_streak_pill, currentStreak),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Text(
                        text = motivationText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPerfectDay) palette.textPrimary else palette.textSecondary,
                        fontWeight = if (isPerfectDay) FontWeight.Medium else FontWeight.Normal
                    )

                    GlowingProgressBar(
                        ratio = completionRatio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )
                }
            }
        }

        // Sleek Scrollable Horizontal Calendar Strip
        if (calendarStrip.isNotEmpty()) {
            val listState = rememberLazyListState()
            LaunchedEffect(calendarStrip.size) {
                if (calendarStrip.isNotEmpty()) {
                    listState.scrollToItem(calendarStrip.lastIndex)
                }
            }

            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_day_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(calendarStrip, key = { it.epochDay }) { dayItem ->
                    CalendarDayPill(
                        item = dayItem,
                        onClick = { onSelectDay(dayItem.epochDay) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PerfectDaySparkleLayer(modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    val infinite = rememberInfiniteTransition(label = "perfectSparkles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparklePhase"
    )

    Canvas(modifier = modifier) {
        val motes = listOf(
            Triple(0.14f, 0.22f, 0.0f),
            Triple(0.36f, 0.78f, 1.3f),
            Triple(0.62f, 0.20f, 2.4f),
            Triple(0.84f, 0.72f, 3.8f),
            Triple(0.92f, 0.28f, 5.0f)
        )
        motes.forEachIndexed { idx, (fx, fy, offset) ->
            val twinkle = ((sin(phase + offset) + 1f) * 0.5f).coerceIn(0.15f, 1f)
            val color = if (idx % 2 == 0) palette.chartGlowStart else palette.trophyGold
            val center = Offset(size.width * fx, size.height * fy - twinkle * 4.dp.toPx())
            drawCircle(
                color = color.copy(alpha = 0.28f * twinkle),
                radius = (2.5f + 2f * twinkle).dp.toPx(),
                center = center
            )
            drawCircle(
                color = color.copy(alpha = 0.65f * twinkle),
                radius = 1.6.dp.toPx(),
                center = center
            )
        }
    }
}

@Composable
private fun CompletionRing(
    ratio: Float,
    isPerfect: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "ringRatio"
    )
    val percent = (animatedRatio * 100f).roundToInt()

    val pulseTransition = rememberInfiniteTransition(label = "ringPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.44f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 7.dp.toPx()
            val inset = strokePx / 2f + 3.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Subtle frosted background track
            drawArc(
                color = palette.divider.copy(alpha = if (palette.isLightFrosted) 0.28f else 0.36f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedRatio > 0.005f) {
                rotate(degrees = -90f) {
                    val sweep = animatedRatio * 360f
                    val arcBrush = Brush.sweepGradient(
                        0.0f to palette.chartGlowStart,
                        0.5f to palette.chartGlowEnd,
                        1.0f to palette.chartGlowStart
                    )
                    if (isPerfect) {
                        drawArc(
                            color = palette.chartGlowStart.copy(alpha = pulse),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx + 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    drawArc(
                        brush = arcBrush,
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Text(
            text = "$percent%",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )
    }
}

@Composable
fun GlowingProgressBar(
    ratio: Float,
    modifier: Modifier = Modifier,
    startColor: Color? = null,
    endColor: Color? = null
) {
    val palette = LocalGlassPalette.current
    val animatedRatio by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "barRatio"
    )
    val cStart = startColor ?: palette.chartGlowStart
    val cEnd = endColor ?: palette.chartGlowEnd

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.pillFill)
    ) {
        if (animatedRatio > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(cStart, cEnd))
                    )
            )
        }
    }
}

@Composable
private fun CalendarDayPill(
    item: DayStripItem,
    onClick: () -> Unit
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(16.dp)

    val bgBrush = if (item.isSelected) {
        Brush.verticalGradient(
            listOf(
                palette.chartGlowStart.copy(alpha = if (palette.isLightFrosted) 0.22f else 0.34f),
                palette.chartGlowEnd.copy(alpha = if (palette.isLightFrosted) 0.14f else 0.20f)
            )
        )
    } else {
        Brush.verticalGradient(listOf(palette.cardFillTop, palette.cardFillBottom))
    }

    val borderBrush = if (item.isSelected) {
        Brush.linearGradient(
            listOf(
                palette.chartGlowStart.copy(alpha = 0.85f),
                palette.chartGlowEnd.copy(alpha = 0.70f)
            )
        )
    } else {
        Brush.linearGradient(listOf(palette.borderTopLeft.copy(alpha = 0.48f), palette.borderBottomRight))
    }

    Column(
        modifier = Modifier
            .width(46.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (item.isSelected) 1.2.dp else 0.8.dp,
                brush = borderBrush,
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("day_pill_${item.epochDay}")
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = item.weekdayShort.take(3),
            style = MaterialTheme.typography.labelSmall,
            color = if (item.isSelected) palette.textPrimary else palette.textTertiary,
            fontWeight = if (item.isSelected || item.isToday) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = item.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary
        )

        Box(
            modifier = Modifier.size(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                when {
                    item.completionRatio >= 0.99f -> {
                        drawCircle(
                            brush = Brush.linearGradient(listOf(palette.chartGlowStart, palette.chartGlowEnd)),
                            radius = size.minDimension * 0.44f
                        )
                    }
                    item.completionRatio > 0f -> {
                        drawCircle(
                            color = palette.divider,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        drawArc(
                            color = palette.chartGlowStart,
                            startAngle = -90f,
                            sweepAngle = 360f * item.completionRatio,
                            useCenter = false,
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    else -> {
                        drawCircle(
                            color = palette.divider,
                            radius = size.minDimension * 0.20f
                        )
                    }
                }
            }
        }
    }
}
