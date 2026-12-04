package com.example.data

enum class HabitFrequency(val key: String) {
    DAILY("DAILY"),
    WEEKDAYS("WEEKDAYS"),
    WEEKENDS("WEEKENDS"),
    CUSTOM("CUSTOM");

    fun isScheduledOn(epochDay: Long, customDaysMask: Int): Boolean {
        val dow = DateUtils.dayOfWeekIndex(epochDay) // 0=Mon .. 6=Sun
        return when (this) {
            DAILY -> true
            WEEKDAYS -> dow in 0..4
            WEEKENDS -> dow in 5..6
            CUSTOM -> {
                if (customDaysMask == 0) true else (customDaysMask and (1 shl dow)) != 0
            }
        }
    }

    fun shortLabel(customDaysMask: Int): String {
        return when (this) {
            DAILY -> "Daily"
            WEEKDAYS -> "Weekdays"
            WEEKENDS -> "Weekends"
            CUSTOM -> {
                val labels = listOf("M", "T", "W", "T", "F", "S", "S")
                val active = labels.indices.filter { (customDaysMask and (1 shl it)) != 0 }
                if (active.size == 7 || active.isEmpty()) "Daily"
                else active.joinToString("·") { labels[it] }
            }
        }
    }

    companion object {
        const val MASK_ALL_DAYS = 0b1111111
        const val MASK_WEEKDAYS = 0b0011111
        const val MASK_WEEKENDS = 0b1100000
        const val MASK_MWF = 0b0010101

        fun fromKey(key: String): HabitFrequency {
            return entries.firstOrNull { it.key == key } ?: DAILY
        }
    }
}
