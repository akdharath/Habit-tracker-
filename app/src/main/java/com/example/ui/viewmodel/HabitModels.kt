package com.example.ui.viewmodel

import com.example.data.HabitCompletionEntity
import com.example.data.HabitEntity
import com.example.data.HabitFrequency
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.paletteForTheme

enum class AppTab {
    TODAY,
    INSIGHTS
}

enum class ChartMode {
    TREND,
    WEEKLY,
    MONTHLY
}

data class HabitUiItem(
    val entity: HabitEntity,
    val isScheduledOnSelectedDay: Boolean,
    val isCompletedOnSelectedDay: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val consistency14Day: Float,
    val totalCompletions: Int,
    val recent7DaysCompleted: List<Boolean> = emptyList()
) {
    val frequency: HabitFrequency get() = HabitFrequency.fromKey(entity.frequencyKey)
}

data class DayStripItem(
    val epochDay: Long,
    val dayInitial: String,
    val weekdayShort: String,
    val dayOfMonth: Int,
    val completionRatio: Float,
    val isToday: Boolean,
    val isSelected: Boolean
)

data class HeatmapDay(
    val epochDay: Long,
    val dayOfMonth: Int,
    val ratio: Float,
    val isToday: Boolean
)

data class ChartPoint(
    val label: String,
    val subLabel: String,
    val ratio: Float,
    val completedCount: Int,
    val scheduledCount: Int
)

data class CategoryStat(
    val category: String,
    val habitCount: Int,
    val consistencyRatio: Float,
    val accentColorHex: Long
)

data class DeletedHabitUndoState(
    val habit: HabitEntity,
    val completions: List<HabitCompletionEntity>,
    val remainingFraction: Float
)

data class HabitUiState(
    val isLoading: Boolean = true,
    val selectedTheme: AppThemeId = AppThemeId.PRISM_MIX,
    val isThemePickerOpen: Boolean = false,
    val activeTab: AppTab = AppTab.TODAY,
    val todayEpochDay: Long = 0L,
    val selectedEpochDay: Long = 0L,
    val calendarStrip: List<DayStripItem> = emptyList(),
    val heatmap28Days: List<HeatmapDay> = emptyList(),
    val habits: List<HabitUiItem> = emptyList(),
    val completedCountForSelectedDay: Int = 0,
    val scheduledCountForSelectedDay: Int = 0,
    val selectedDayCompletionRatio: Float = 0f,
    val currentOverallStreak: Int = 0,
    val bestOverallStreak: Int = 0,
    val averageConsistency7Day: Float = 0f,
    val totalCheckIns: Int = 0,
    val perfectDaysCount: Int = 0,
    val chartMode: ChartMode = ChartMode.TREND,
    val chartPoints: List<ChartPoint> = emptyList(),
    val categoryStats: List<CategoryStat> = emptyList(),
    val undoState: DeletedHabitUndoState? = null,
    val isEditorOpen: Boolean = false,
    val editingHabit: HabitEntity? = null
) {
    val isLightFrostedMode: Boolean get() = paletteForTheme(selectedTheme).isLightFrosted
}
