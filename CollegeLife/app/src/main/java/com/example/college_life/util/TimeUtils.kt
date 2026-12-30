package com.example.college_life.util

import com.example.college_life.domain.model.WeekDay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Small date/time helpers built on java.util so they work on every Android version.
 */
object TimeUtils {

    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    // ---- "now" helpers -----------------------------------------------------

    fun weekDayOf(millis: Long = System.currentTimeMillis()): WeekDay {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        return WeekDay.fromCalendarDay(calendar.get(Calendar.DAY_OF_WEEK))
    }

    fun minutesOfDay(millis: Long = System.currentTimeMillis()): Int {
        val calendar = Calendar.getInstance().apply { timeInMillis = millis }
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    }

    // ---- Class times (minutes since midnight) ------------------------------

    fun formatTime(minutes: Int, includeMeridiem: Boolean = true): String {
        val hour24 = (minutes / 60) % 24
        val minute = minutes % 60
        val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
        val base = "$hour12:${minute.toString().padStart(2, '0')}"
        val suffix = if (hour24 < 12) "AM" else "PM"
        return if (includeMeridiem) "$base $suffix" else base
    }

    /** "7:00 – 11:00 AM" or "11:00 AM – 1:00 PM" when the range crosses noon. */
    fun formatRange(startMinutes: Int, endMinutes: Int): String {
        val sameMeridiem = (startMinutes / 60 < 12) == (endMinutes / 60 < 12)
        val start = formatTime(startMinutes, includeMeridiem = !sameMeridiem)
        return "$start – ${formatTime(endMinutes)}"
    }

    /** "19 min", "2 h", "2 h 10 min". */
    fun formatDuration(totalMinutes: Int): String {
        val minutes = totalMinutes.coerceAtLeast(0)
        val hours = minutes / 60
        val rest = minutes % 60
        return when {
            hours == 0 -> "$rest min"
            rest == 0 -> "$hours h"
            else -> "$hours h $rest min"
        }
    }

    // ---- Dates / deadlines -------------------------------------------------

    fun startOfDayMillis(millis: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /** End of the day that is [days] from today (23:59). */
    fun dueMillisInDays(days: Int): Long {
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, days)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /** Whole calendar days from today until [dueMillis]. Negative = overdue. */
    fun daysUntil(dueMillis: Long): Int {
        val diff = startOfDayMillis(dueMillis) - startOfDayMillis()
        return Math.round(diff / DAY_MILLIS.toDouble()).toInt()
    }

    // ---- Material3 DatePicker works in UTC: it reports "midnight UTC of the chosen date" ----

    /** Today's calendar date expressed as midnight UTC (the DatePicker's own convention). */
    fun todayAsUtcMidnightMillis(): Long {
        val local = Calendar.getInstance()
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    /** Days from today to the date the DatePicker returned (midnight UTC of that date). */
    fun daysFromTodayForUtcDate(utcMidnightMillis: Long): Int {
        val chosen = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            .apply { timeInMillis = utcMidnightMillis }
        val localDay = Calendar.getInstance().apply {
            clear()
            set(chosen.get(Calendar.YEAR), chosen.get(Calendar.MONTH), chosen.get(Calendar.DAY_OF_MONTH))
        }
        return daysUntil(localDay.timeInMillis)
    }

    fun formatDueDate(dueMillis: Long): String =
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(dueMillis))

    fun formatFullDate(millis: Long): String =
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(millis))

    fun dueLabel(dueMillis: Long, completed: Boolean = false): String {
        if (completed) return "Due ${formatDueDate(dueMillis)}"
        val days = daysUntil(dueMillis)
        return when {
            days < -1 -> "Overdue by ${-days} days"
            days == -1 -> "Overdue by 1 day"
            days == 0 -> "Due today"
            days == 1 -> "Due tomorrow"
            else -> "Due ${formatDueDate(dueMillis)}"
        }
    }
}
