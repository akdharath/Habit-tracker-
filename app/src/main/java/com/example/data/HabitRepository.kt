package com.example.data

import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.flow.Flow

class HabitRepository(
    private val dao: HabitDao,
    private val preferences: AppPreferences
) {
    val habitsFlow: Flow<List<HabitEntity>> = dao.observeAllHabits()
    val completionsFlow: Flow<List<HabitCompletionEntity>> = dao.observeAllCompletions()
    val selectedThemeFlow: Flow<AppThemeId> = preferences.selectedThemeFlow

    suspend fun setSelectedTheme(themeId: AppThemeId) {
        preferences.setSelectedTheme(themeId)
    }

    suspend fun ensureSampleHabitsSeeded() {
        if (preferences.hasSeededDefaults()) return
        if (dao.countHabits() > 0) {
            preferences.markDefaultsSeeded()
            return
        }

        val today = DateUtils.todayEpochDay()
        val createdDay = today - 21L

        val h1 = dao.insertHabit(
            HabitEntity(
                name = "Morning Meditation",
                emoji = "🧘",
                category = "Mind",
                accentColorHex = 0xFF00F0FFL,
                frequencyKey = HabitFrequency.DAILY.key,
                customDaysMask = HabitFrequency.MASK_ALL_DAYS,
                sortOrder = 0,
                createdAtEpochDay = createdDay
            )
        )
        val h2 = dao.insertHabit(
            HabitEntity(
                name = "Hydrate 2.5L Water",
                emoji = "💧",
                category = "Wellness",
                accentColorHex = 0xFF00FFA3L,
                frequencyKey = HabitFrequency.DAILY.key,
                customDaysMask = HabitFrequency.MASK_ALL_DAYS,
                sortOrder = 1,
                createdAtEpochDay = createdDay
            )
        )
        val h3 = dao.insertHabit(
            HabitEntity(
                name = "Deep Reading 30m",
                emoji = "📚",
                category = "Focus",
                accentColorHex = 0xFFA855F7L,
                frequencyKey = HabitFrequency.DAILY.key,
                customDaysMask = HabitFrequency.MASK_ALL_DAYS,
                sortOrder = 2,
                createdAtEpochDay = createdDay
            )
        )
        val h4 = dao.insertHabit(
            HabitEntity(
                name = "Evening Movement",
                emoji = "🏃",
                category = "Fitness",
                accentColorHex = 0xFFFF2E93L,
                frequencyKey = HabitFrequency.DAILY.key,
                customDaysMask = HabitFrequency.MASK_ALL_DAYS,
                sortOrder = 3,
                createdAtEpochDay = createdDay
            )
        )

        // Seed realistic completion history over the past 20 days so charts & streaks shine immediately
        val completions = mutableListOf<HabitCompletionEntity>()
        val h1Offsets = listOf(0, 1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 13, 14, 15, 17, 18, 19)
        val h2Offsets = listOf(0, 1, 2, 3, 4, 5, 6, 8, 9, 10, 12, 13, 14, 16, 18, 20)
        val h3Offsets = listOf(1, 2, 3, 4, 6, 7, 8, 10, 11, 12, 14, 15, 18, 19)
        val h4Offsets = listOf(1, 2, 3, 5, 6, 7, 9, 11, 13, 15, 16, 17, 20)

        h1Offsets.forEach { completions.add(HabitCompletionEntity(h1, today - it)) }
        h2Offsets.forEach { completions.add(HabitCompletionEntity(h2, today - it)) }
        h3Offsets.forEach { completions.add(HabitCompletionEntity(h3, today - it)) }
        h4Offsets.forEach { completions.add(HabitCompletionEntity(h4, today - it)) }

        dao.insertCompletions(completions)
        preferences.markDefaultsSeeded()
    }

    suspend fun createHabit(
        name: String,
        emoji: String,
        category: String,
        accentColorHex: Long,
        frequency: HabitFrequency,
        customDaysMask: Int
    ) {
        val nextOrder = dao.getMaxSortOrder() + 1
        dao.insertHabit(
            HabitEntity(
                name = name.trim(),
                emoji = emoji,
                category = category,
                accentColorHex = accentColorHex,
                frequencyKey = frequency.key,
                customDaysMask = customDaysMask,
                sortOrder = nextOrder,
                createdAtEpochDay = DateUtils.todayEpochDay()
            )
        )
    }

    suspend fun updateHabit(habit: HabitEntity) {
        dao.updateHabit(habit)
    }

    suspend fun toggleCompletion(habitId: Long, dateEpochDay: Long, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            dao.deleteCompletion(habitId, dateEpochDay)
        } else {
            dao.insertCompletion(HabitCompletionEntity(habitId = habitId, dateEpochDay = dateEpochDay))
        }
    }

    suspend fun deleteHabitAndReturnCompletions(habit: HabitEntity): List<HabitCompletionEntity> {
        val existingCompletions = dao.getCompletionsForHabit(habit.id)
        dao.deleteHabitById(habit.id)
        return existingCompletions
    }

    suspend fun restoreHabit(habit: HabitEntity, completions: List<HabitCompletionEntity>) {
        dao.restoreHabitWithCompletions(habit, completions)
    }

    suspend fun reorderHabits(orderedHabits: List<HabitEntity>) {
        val updated = orderedHabits.mapIndexed { index, entity ->
            entity.copy(sortOrder = index)
        }
        dao.updateHabits(updated)
    }
}
