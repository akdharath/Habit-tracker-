package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.DateUtils
import com.example.data.HabitCompletionEntity
import com.example.data.HabitEntity
import com.example.data.HabitFrequency
import com.example.data.HabitRepository
import com.example.data.LuminaDatabase
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository = HabitRepository(
        dao = LuminaDatabase.getInstance(application).habitDao(),
        preferences = AppPreferences(application)
    )

    private val todayEpochDay = DateUtils.todayEpochDay()
    private val selectedEpochDayFlow = MutableStateFlow(todayEpochDay)
    private val activeTabFlow = MutableStateFlow(AppTab.TODAY)
    private val chartModeFlow = MutableStateFlow(ChartMode.TREND)
    private val undoStateFlow = MutableStateFlow<DeletedHabitUndoState?>(null)
    private val editorStateFlow = MutableStateFlow<Pair<Boolean, HabitEntity?>>(false to null)
    private val themePickerOpenFlow = MutableStateFlow(false)

    private var undoTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSampleHabitsSeeded()
        }
    }

    private val uiControlsFlow = combine(
        selectedEpochDayFlow,
        activeTabFlow,
        chartModeFlow,
        undoStateFlow,
        combine(editorStateFlow, themePickerOpenFlow) { editor, themeOpen -> editor to themeOpen }
    ) { selectedDay, activeTab, chartMode, undoState, (editorState, themeOpen) ->
        UiControlSnapshot(
            selectedDay = selectedDay,
            activeTab = activeTab,
            chartMode = chartMode,
            undoState = undoState,
            isEditorOpen = editorState.first,
            editingHabit = editorState.second,
            isThemePickerOpen = themeOpen
        )
    }

    val uiState: StateFlow<HabitUiState> = combine(
        repository.habitsFlow,
        repository.completionsFlow,
        repository.selectedThemeFlow,
        uiControlsFlow
    ) { habits, completions, selectedTheme, controls ->
        buildUiState(
            habits = habits,
            completions = completions,
            selectedTheme = selectedTheme,
            controls = controls
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitUiState(
            isLoading = true,
            todayEpochDay = todayEpochDay,
            selectedEpochDay = todayEpochDay
        )
    )

    fun selectTab(tab: AppTab) {
        activeTabFlow.value = tab
    }

    fun selectDay(epochDay: Long) {
        if (epochDay <= todayEpochDay) {
            selectedEpochDayFlow.value = epochDay
        }
    }

    fun jumpToToday() {
        selectedEpochDayFlow.value = todayEpochDay
    }

    fun selectChartMode(mode: ChartMode) {
        chartModeFlow.value = mode
    }

    fun openThemePicker() {
        themePickerOpenFlow.value = true
    }

    fun closeThemePicker() {
        themePickerOpenFlow.value = false
    }

    fun selectTheme(themeId: AppThemeId) {
        viewModelScope.launch {
            repository.setSelectedTheme(themeId)
        }
    }

    fun openCreateModal() {
        editorStateFlow.value = true to null
    }

    fun openEditModal(habit: HabitEntity) {
        editorStateFlow.value = true to habit
    }

    fun closeEditorModal() {
        editorStateFlow.value = false to null
    }

    fun saveHabit(
        name: String,
        emoji: String,
        category: String,
        accentColorHex: Long,
        frequency: HabitFrequency,
        customDaysMask: Int
    ) {
        val editing = editorStateFlow.value.second
        closeEditorModal()
        viewModelScope.launch {
            if (editing == null) {
                repository.createHabit(
                    name = name,
                    emoji = emoji,
                    category = category,
                    accentColorHex = accentColorHex,
                    frequency = frequency,
                    customDaysMask = customDaysMask
                )
            } else {
                repository.updateHabit(
                    editing.copy(
                        name = name.trim(),
                        emoji = emoji,
                        category = category,
                        accentColorHex = accentColorHex,
                        frequencyKey = frequency.key,
                        customDaysMask = customDaysMask
                    )
                )
            }
        }
    }

    fun toggleHabitCompletion(habitId: Long) {
        val currentState = uiState.value
        val item = currentState.habits.firstOrNull { it.entity.id == habitId } ?: return
        val day = currentState.selectedEpochDay
        viewModelScope.launch {
            repository.toggleCompletion(
                habitId = habitId,
                dateEpochDay = day,
                currentlyCompleted = item.isCompletedOnSelectedDay
            )
        }
    }

    fun deleteHabitWithUndo(habit: HabitEntity) {
        undoTimerJob?.cancel()
        viewModelScope.launch {
            val savedCompletions = repository.deleteHabitAndReturnCompletions(habit)
            undoStateFlow.value = DeletedHabitUndoState(
                habit = habit,
                completions = savedCompletions,
                remainingFraction = 1f
            )
            undoTimerJob = launch {
                val totalMs = 5_000L
                val stepMs = 50L
                var elapsed = 0L
                while (elapsed < totalMs) {
                    delay(stepMs)
                    elapsed += stepMs
                    val fraction = (1f - (elapsed.toFloat() / totalMs.toFloat())).coerceIn(0f, 1f)
                    val current = undoStateFlow.value
                    if (current != null && current.habit.id == habit.id) {
                        undoStateFlow.value = current.copy(remainingFraction = fraction)
                    } else {
                        break
                    }
                }
                val current = undoStateFlow.value
                if (current != null && current.habit.id == habit.id) {
                    undoStateFlow.value = null
                }
            }
        }
    }

    fun undoDelete() {
        val pending = undoStateFlow.value ?: return
        undoTimerJob?.cancel()
        undoStateFlow.value = null
        viewModelScope.launch {
            repository.restoreHabit(pending.habit, pending.completions)
        }
    }

    fun dismissUndoToast() {
        undoTimerJob?.cancel()
        undoStateFlow.value = null
    }

    fun moveHabit(fromIndex: Int, toIndex: Int) {
        val currentList = uiState.value.habits.map { it.entity }.toMutableList()
        if (fromIndex !in currentList.indices || toIndex !in currentList.indices || fromIndex == toIndex) {
            return
        }
        val moved = currentList.removeAt(fromIndex)
        currentList.add(toIndex, moved)
        viewModelScope.launch {
            repository.reorderHabits(currentList)
        }
    }

    private fun buildUiState(
        habits: List<HabitEntity>,
        completions: List<HabitCompletionEntity>,
        selectedTheme: AppThemeId,
        controls: UiControlSnapshot
    ): HabitUiState {
        val completionsByHabit: Map<Long, Set<Long>> = completions
            .groupBy { it.habitId }
            .mapValues { (_, list) -> list.map { it.dateEpochDay }.toSet() }

        val completionsByDay: Map<Long, Set<Long>> = completions
            .groupBy { it.dateEpochDay }
            .mapValues { (_, list) -> list.map { it.habitId }.toSet() }

        // Build individual habit UI items
        val last14Days = DateUtils.lastNDays(14, todayEpochDay)
        val last7ForChain = DateUtils.lastNDays(7, todayEpochDay)
        val habitUiItems = habits.map { entity ->
            val freq = HabitFrequency.fromKey(entity.frequencyKey)
            val completedDays = completionsByHabit[entity.id].orEmpty()
            val isScheduledSelected = freq.isScheduledOn(controls.selectedDay, entity.customDaysMask)
            val isCompletedSelected = controls.selectedDay in completedDays

            val (curStreak, bestStreak) = calculateHabitStreaks(
                freq = freq,
                customDaysMask = entity.customDaysMask,
                completedDays = completedDays,
                today = todayEpochDay
            )

            val scheduled14 = last14Days.count { freq.isScheduledOn(it, entity.customDaysMask) }
            val completed14 = last14Days.count { it in completedDays && freq.isScheduledOn(it, entity.customDaysMask) }
            val consistency14 = if (scheduled14 > 0) completed14.toFloat() / scheduled14 else 0f
            val chain7 = last7ForChain.map { it in completedDays }

            HabitUiItem(
                entity = entity,
                isScheduledOnSelectedDay = isScheduledSelected,
                isCompletedOnSelectedDay = isCompletedSelected,
                currentStreak = curStreak,
                bestStreak = bestStreak,
                consistency14Day = consistency14,
                totalCompletions = completedDays.size,
                recent7DaysCompleted = chain7
            )
        }

        // Selected day completion summary
        val scheduledForSelected = habitUiItems.filter { it.isScheduledOnSelectedDay }
        val completedForSelected = scheduledForSelected.count { it.isCompletedOnSelectedDay }
        val selectedRatio = if (scheduledForSelected.isNotEmpty()) {
            completedForSelected.toFloat() / scheduledForSelected.size
        } else {
            0f
        }

        // Helper for daily completion ratio on any epochDay
        fun dailyStatsFor(day: Long): Pair<Int, Int> {
            if (habits.isEmpty()) return 0 to 0
            val doneIds = completionsByDay[day].orEmpty()
            var scheduled = 0
            var done = 0
            habits.forEach { h ->
                val freq = HabitFrequency.fromKey(h.frequencyKey)
                if (freq.isScheduledOn(day, h.customDaysMask)) {
                    scheduled++
                    if (h.id in doneIds) done++
                }
            }
            return done to scheduled
        }

        // Scrollable 14-day calendar strip (shows last 7 days at the trailing edge, scrollable further back)
        val stripDays = DateUtils.lastNDays(14, todayEpochDay).map { day ->
            val (done, scheduled) = dailyStatsFor(day)
            DayStripItem(
                epochDay = day,
                dayInitial = DateUtils.formatDayInitial(day),
                weekdayShort = DateUtils.formatWeekdayShort(day),
                dayOfMonth = DateUtils.dayOfMonth(day),
                completionRatio = if (scheduled > 0) done.toFloat() / scheduled else 0f,
                isToday = day == todayEpochDay,
                isSelected = day == controls.selectedDay
            )
        }

        // 28-day visual consistency mosaic for high-retention pattern feedback
        val heatmap28 = DateUtils.lastNDays(28, todayEpochDay).map { day ->
            val (done, scheduled) = dailyStatsFor(day)
            HeatmapDay(
                epochDay = day,
                dayOfMonth = DateUtils.dayOfMonth(day),
                ratio = if (scheduled > 0) done.toFloat() / scheduled else 0f,
                isToday = day == todayEpochDay
            )
        }

        // Overall streaks (days with >= 50% habits completed, or at least 1 if only 1 habit)
        val (overallCurrentStreak, overallBestStreak, perfectDays) = calculateOverallStreaks(
            today = todayEpochDay,
            dailyStatsProvider = ::dailyStatsFor
        )

        // 7-day average consistency
        val last7Days = DateUtils.lastNDays(7, todayEpochDay)
        val avg7 = if (habits.isEmpty()) {
            0f
        } else {
            last7Days.map { day ->
                val (d, s) = dailyStatsFor(day)
                if (s > 0) d.toFloat() / s else 0f
            }.average().toFloat()
        }

        // Chart points for selected ChartMode
        val chartPoints = buildChartPoints(
            mode = controls.chartMode,
            today = todayEpochDay,
            dailyStatsProvider = ::dailyStatsFor
        )

        // Category breakdown
        val categoryStats = habitUiItems
            .groupBy { it.entity.category }
            .map { (cat, items) ->
                CategoryStat(
                    category = cat,
                    habitCount = items.size,
                    consistencyRatio = items.map { it.consistency14Day }.average().toFloat(),
                    accentColorHex = items.first().entity.accentColorHex
                )
            }
            .sortedByDescending { it.consistencyRatio }

        return HabitUiState(
            isLoading = false,
            selectedTheme = selectedTheme,
            isThemePickerOpen = controls.isThemePickerOpen,
            activeTab = controls.activeTab,
            todayEpochDay = todayEpochDay,
            selectedEpochDay = controls.selectedDay,
            calendarStrip = stripDays,
            heatmap28Days = heatmap28,
            habits = habitUiItems,
            completedCountForSelectedDay = completedForSelected,
            scheduledCountForSelectedDay = scheduledForSelected.size,
            selectedDayCompletionRatio = selectedRatio,
            currentOverallStreak = overallCurrentStreak,
            bestOverallStreak = overallBestStreak,
            averageConsistency7Day = avg7,
            totalCheckIns = completions.size,
            perfectDaysCount = perfectDays,
            chartMode = controls.chartMode,
            chartPoints = chartPoints,
            categoryStats = categoryStats,
            undoState = controls.undoState,
            isEditorOpen = controls.isEditorOpen,
            editingHabit = controls.editingHabit
        )
    }

    private fun calculateHabitStreaks(
        freq: HabitFrequency,
        customDaysMask: Int,
        completedDays: Set<Long>,
        today: Long
    ): Pair<Int, Int> {
        if (completedDays.isEmpty()) return 0 to 0

        // Current streak walking backwards from today (if today isn't completed yet, allow yesterday to continue streak)
        var current = 0
        var cursor = today
        var started = false
        for (i in 0 until 365) {
            val scheduled = freq.isScheduledOn(cursor, customDaysMask)
            if (scheduled) {
                if (cursor in completedDays) {
                    current++
                    started = true
                } else if (cursor == today && !started) {
                    // Today still in progress; check yesterday
                } else {
                    break
                }
            }
            cursor--
        }

        // Best streak over the last 120 days
        var best = current
        var run = 0
        val startDay = minOf(today - 120L, completedDays.minOrNull() ?: today)
        for (day in startDay..today) {
            if (freq.isScheduledOn(day, customDaysMask)) {
                if (day in completedDays) {
                    run++
                    if (run > best) best = run
                } else {
                    run = 0
                }
            }
        }
        return current to best
    }

    private fun calculateOverallStreaks(
        today: Long,
        dailyStatsProvider: (Long) -> Pair<Int, Int>
    ): Triple<Int, Int, Int> {
        var current = 0
        var started = false
        for (offset in 0 until 180) {
            val day = today - offset
            val (done, scheduled) = dailyStatsProvider(day)
            if (scheduled == 0) continue
            val hitGoal = done > 0 && (done.toFloat() / scheduled) >= 0.5f
            if (hitGoal) {
                current++
                started = true
            } else if (offset == 0 && !started) {
                // Today still in progress
            } else {
                break
            }
        }

        var best = current
        var run = 0
        var perfectDays = 0
        for (day in (today - 90L)..today) {
            val (done, scheduled) = dailyStatsProvider(day)
            if (scheduled == 0) continue
            if (done == scheduled) perfectDays++
            val hitGoal = done > 0 && (done.toFloat() / scheduled) >= 0.5f
            if (hitGoal) {
                run++
                if (run > best) best = run
            } else {
                run = 0
            }
        }

        return Triple(current, best, perfectDays)
    }

    private fun buildChartPoints(
        mode: ChartMode,
        today: Long,
        dailyStatsProvider: (Long) -> Pair<Int, Int>
    ): List<ChartPoint> {
        return when (mode) {
            ChartMode.TREND -> {
                DateUtils.lastNDays(7, today).map { day ->
                    val (done, scheduled) = dailyStatsProvider(day)
                    ChartPoint(
                        label = DateUtils.formatWeekdayShort(day),
                        subLabel = DateUtils.formatShortDate(day),
                        ratio = if (scheduled > 0) done.toFloat() / scheduled else 0f,
                        completedCount = done,
                        scheduledCount = scheduled
                    )
                }
            }
            ChartMode.WEEKLY -> {
                DateUtils.lastNDays(7, today).map { day ->
                    val (done, scheduled) = dailyStatsProvider(day)
                    ChartPoint(
                        label = DateUtils.formatWeekdayShort(day),
                        subLabel = DateUtils.formatShortDate(day),
                        ratio = if (scheduled > 0) done.toFloat() / scheduled else 0f,
                        completedCount = done,
                        scheduledCount = scheduled
                    )
                }
            }
            ChartMode.MONTHLY -> {
                // 4 rolling 7-day weekly buckets covering the past 28 days
                (3 downTo 0).map { weekBack ->
                    val endDay = today - (weekBack * 7L)
                    val startDay = endDay - 6L
                    var totalDone = 0
                    var totalScheduled = 0
                    for (d in startDay..endDay) {
                        val (done, scheduled) = dailyStatsProvider(d)
                        totalDone += done
                        totalScheduled += scheduled
                    }
                    ChartPoint(
                        label = if (weekBack == 0) "This Wk" else "W-${weekBack}",
                        subLabel = "${DateUtils.formatShortDate(startDay)} – ${DateUtils.formatShortDate(endDay)}",
                        ratio = if (totalScheduled > 0) totalDone.toFloat() / totalScheduled else 0f,
                        completedCount = totalDone,
                        scheduledCount = totalScheduled
                    )
                }
            }
        }
    }

    private data class UiControlSnapshot(
        val selectedDay: Long,
        val activeTab: AppTab,
        val chartMode: ChartMode,
        val undoState: DeletedHabitUndoState?,
        val isEditorOpen: Boolean,
        val editingHabit: HabitEntity?,
        val isThemePickerOpen: Boolean
    )
}
