package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String,
    val category: String,
    val accentColorHex: Long,
    val frequencyKey: String = HabitFrequency.DAILY.key,
    val customDaysMask: Int = HabitFrequency.MASK_ALL_DAYS,
    val sortOrder: Int = 0,
    val createdAtEpochDay: Long = DateUtils.todayEpochDay()
)

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "dateEpochDay"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId"]), Index(value = ["dateEpochDay"])]
)
data class HabitCompletionEntity(
    val habitId: Long,
    val dateEpochDay: Long,
    val completedAtMillis: Long = System.currentTimeMillis()
)
