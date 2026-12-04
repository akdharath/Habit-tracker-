package com.example.ui.screens

import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.HabitEntity
import com.example.ui.components.DailyProgressHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.HabitItemCard
import com.example.ui.components.ProgressChartCard
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.ChartMode
import com.example.ui.viewmodel.HabitUiState

@Composable
fun TodayScreen(
    state: HabitUiState,
    onOpenThemePicker: () -> Unit,
    onSelectDay: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectChartMode: (ChartMode) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onMoveHabit: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val itemSwapThresholdPx = with(density) { 82.dp.toPx() }

    var draggingHabitId by remember { mutableStateOf<Long?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val latestHabits by rememberUpdatedState(state.habits)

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
            // 1. Greeting, Daily Completion Ring & Horizontal 7-Day+ Strip
            item(key = "header") {
                DailyProgressHeader(
                    todayEpochDay = state.todayEpochDay,
                    selectedEpochDay = state.selectedEpochDay,
                    completedCount = state.completedCountForSelectedDay,
                    scheduledCount = state.scheduledCountForSelectedDay,
                    completionRatio = state.selectedDayCompletionRatio,
                    currentStreak = state.currentOverallStreak,
                    calendarStrip = state.calendarStrip,
                    onOpenThemePicker = onOpenThemePicker,
                    onSelectDay = onSelectDay,
                    onJumpToToday = onJumpToToday
                )
            }

            // 2. Daily Habits Section Header
            item(key = "habits_section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_habits),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    if (state.habits.isNotEmpty()) {
                        Text(
                            text = "${state.completedCountForSelectedDay}/${state.scheduledCountForSelectedDay}",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.chartGlowEnd
                        )
                    }
                }
            }

            // 3. Daily Habit Cards with Swipe-Left CRUD & Drag-to-Reorder
            if (state.habits.isEmpty() && !state.isLoading) {
                item(key = "empty_state") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(28.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = palette.chartGlowStart,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_habits_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.empty_habits_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.habits,
                    key = { _, item -> item.entity.id }
                ) { index, habitItem ->
                    val isDragging = draggingHabitId == habitItem.entity.id
                    val dragHandleModifier = Modifier.pointerInput(habitItem.entity.id) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                draggingHabitId = habitItem.entity.id
                                dragOffsetY = 0f
                            },
                            onDragEnd = {
                                draggingHabitId = null
                                dragOffsetY = 0f
                            },
                            onDragCancel = {
                                draggingHabitId = null
                                dragOffsetY = 0f
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetY += dragAmount
                                val currentIdx = latestHabits.indexOfFirst { it.entity.id == habitItem.entity.id }
                                if (currentIdx != -1) {
                                    if (dragOffsetY > itemSwapThresholdPx && currentIdx < latestHabits.lastIndex) {
                                        onMoveHabit(currentIdx, currentIdx + 1)
                                        dragOffsetY -= itemSwapThresholdPx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (dragOffsetY < -itemSwapThresholdPx && currentIdx > 0) {
                                        onMoveHabit(currentIdx, currentIdx - 1)
                                        dragOffsetY += itemSwapThresholdPx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        )
                    }

                    HabitItemCard(
                        item = habitItem,
                        canMoveUp = index > 0,
                        canMoveDown = index < state.habits.lastIndex,
                        isDragging = isDragging,
                        dragHandleModifier = dragHandleModifier,
                        onToggleComplete = { onToggleHabit(habitItem.entity.id) },
                        onEdit = { onEditHabit(habitItem.entity) },
                        onDelete = { onDeleteHabit(habitItem.entity) },
                        onMoveUp = { onMoveHabit(index, index - 1) },
                        onMoveDown = { onMoveHabit(index, index + 1) },
                        modifier = Modifier
                            .zIndex(if (isDragging) 4f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                            }
                    )
                }
            }

            // 4. Interactive Glowing Progress Graph & Streaks Card
            item(key = "progress_chart") {
                Spacer(modifier = Modifier.height(4.dp))
                ProgressChartCard(
                    chartMode = state.chartMode,
                    points = state.chartPoints,
                    currentStreak = state.currentOverallStreak,
                    bestStreak = state.bestOverallStreak,
                    avgRate = state.averageConsistency7Day,
                    onSelectMode = onSelectChartMode
                )
            }
        }
    }
}
