package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowingProgressBar
import com.example.ui.components.ProgressChartCard
import com.example.ui.components.ThemeTriggerPill
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.resolveHabitAccent
import com.example.ui.viewmodel.CategoryStat
import com.example.ui.viewmodel.ChartMode
import com.example.ui.viewmodel.HabitUiItem
import com.example.ui.viewmodel.HabitUiState
import com.example.ui.viewmodel.HeatmapDay
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    state: HabitUiState,
    onSelectChartMode: (ChartMode) -> Unit,
    onOpenThemePicker: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    BackHandler(onBack = onNavigateBack)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 132.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "insights_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.insights_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.insights_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }

                    ThemeTriggerPill(onClick = onOpenThemePicker)
                }
            }

            // Full Interactive Chart Card (Trend / Weekly / Monthly)
            item(key = "insights_chart") {
                ProgressChartCard(
                    chartMode = state.chartMode,
                    points = state.chartPoints,
                    currentStreak = state.currentOverallStreak,
                    bestStreak = state.bestOverallStreak,
                    avgRate = state.averageConsistency7Day,
                    onSelectMode = onSelectChartMode
                )
            }

            // 2x2 Frosted KPI Summary Grid
            item(key = "kpi_grid") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InsightKpiCard(
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = palette.chartGlowEnd,
                        value = state.totalCheckIns.toString(),
                        label = stringResource(R.string.total_checkins),
                        modifier = Modifier.weight(1f)
                    )
                    InsightKpiCard(
                        icon = Icons.Rounded.Stars,
                        iconTint = palette.trophyGold,
                        value = state.perfectDaysCount.toString(),
                        label = stringResource(R.string.perfect_days),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 28-Day Visual Rhythm Mosaic (High-Retention Spatial Pattern Grid)
            if (state.heatmap28Days.isNotEmpty()) {
                item(key = "mosaic_28day") {
                    RhythmMosaicCard(days = state.heatmap28Days)
                }
            }

            // Category Balance Section
            if (state.categoryStats.isNotEmpty()) {
                item(key = "category_header") {
                    Text(
                        text = stringResource(R.string.section_category_balance),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item(key = "category_card") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            state.categoryStats.forEach { stat ->
                                CategoryBalanceRow(stat = stat)
                            }
                        }
                    }
                }
            }

            // Per-Habit 14-Day Consistency Leaderboard
            if (state.habits.isNotEmpty()) {
                item(key = "habit_breakdown_header") {
                    Text(
                        text = stringResource(R.string.section_habit_breakdown),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(
                    items = state.habits.sortedByDescending { it.consistency14Day },
                    key = { "insight_${it.entity.id}" }
                ) { habit ->
                    HabitInsightRowCard(item = habit)
                }
            }
        }
    }
}

@Composable
private fun InsightKpiCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun RhythmMosaicCard(
    days: List<HeatmapDay>,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.section_28day_mosaic),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )

                // Minimal Intensity Legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.mosaic_legend_less),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary
                    )
                    listOf(0f, 0.35f, 0.65f, 1f).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (lvl <= 0.01f) palette.pillFill
                                    else palette.chartGlowStart.copy(alpha = 0.25f + 0.75f * lvl)
                                )
                        )
                    }
                    Text(
                        text = stringResource(R.string.mosaic_legend_more),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary
                    )
                }
            }

            // 4 rows of 7 frosted glass mosaic tiles
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                days.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { day ->
                            val tileColor = when {
                                day.ratio >= 0.99f -> palette.chartGlowStart
                                day.ratio >= 0.65f -> palette.chartGlowStart.copy(alpha = 0.68f)
                                day.ratio >= 0.30f -> palette.chartGlowStart.copy(alpha = 0.36f)
                                day.ratio > 0f -> palette.chartGlowStart.copy(alpha = 0.18f)
                                else -> palette.pillFill
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(tileColor)
                                    .then(
                                        if (day.isToday) {
                                            Modifier.border(
                                                width = 1.4.dp,
                                                color = palette.textPrimary,
                                                shape = RoundedCornerShape(7.dp)
                                            )
                                        } else {
                                            Modifier.border(
                                                width = 0.5.dp,
                                                color = palette.divider.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(7.dp)
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day.ratio >= 0.7f) palette.onAccentPrimary else palette.textTertiary,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBalanceRow(stat: CategoryStat) {
    val palette = LocalGlassPalette.current
    val accent = resolveHabitAccent(stat.accentColorHex, palette.isLightFrosted)
    val percent = (stat.consistencyRatio * 100f).roundToInt()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${stat.category} (${stat.habitCount})",
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (palette.isLightFrosted) palette.textPrimary else accent
            )
        }

        GlowingProgressBar(
            ratio = stat.consistencyRatio,
            startColor = accent,
            endColor = palette.chartGlowEnd,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}

@Composable
private fun HabitInsightRowCard(item: HabitUiItem) {
    val palette = LocalGlassPalette.current
    val accent = resolveHabitAccent(item.entity.accentColorHex, palette.isLightFrosted)
    val pct = (item.consistency14Day * 100f).roundToInt()

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.entity.emoji, fontSize = 18.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = palette.streakFlame,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${item.currentStreak}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = palette.trophyGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Best ${item.bestStreak}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (palette.isLightFrosted) palette.textPrimary else accent
                )
            }

            GlowingProgressBar(
                ratio = item.consistency14Day,
                startColor = accent,
                endColor = palette.chartGlowEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
    }
}
