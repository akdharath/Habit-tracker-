package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * API 24+ safe date utilities using integer epoch days (days since 1970-01-01 local midnight).
 */
object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return calendarToEpochDay(cal)
    }

    fun currentHourOfDay(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    fun calendarToEpochDay(cal: Calendar): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return utc.timeInMillis / MILLIS_PER_DAY
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        return Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
        }
    }

    /**
     * Returns 0 = Mon, 1 = Tue, ..., 6 = Sun.
     */
    fun dayOfWeekIndex(epochDay: Long): Int {
        val cal = epochDayToCalendar(epochDay)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun dayOfMonth(epochDay: Long): Int {
        return epochDayToCalendar(epochDay).get(Calendar.DAY_OF_MONTH)
    }

    fun formatFullDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        return sdf.format(epochDayToCalendar(epochDay).time)
    }

    fun formatShortDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        return sdf.format(epochDayToCalendar(epochDay).time)
    }

    fun formatWeekdayShort(epochDay: Long): String {
        val sdf = SimpleDateFormat("EEE", Locale.getDefault())
        return sdf.format(epochDayToCalendar(epochDay).time)
    }

    fun formatDayInitial(epochDay: Long): String {
        return formatWeekdayShort(epochDay).take(1)
    }

    fun lastNDays(count: Int, endEpochDay: Long = todayEpochDay()): List<Long> {
        return ((count - 1) downTo 0).map { offset -> endEpochDay - offset }
    }
}
