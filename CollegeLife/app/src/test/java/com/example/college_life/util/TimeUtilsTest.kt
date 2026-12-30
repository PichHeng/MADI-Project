package com.example.college_life.util

import com.example.college_life.domain.model.WeekDay
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeUtilsTest {

    // ---------------- formatTime / formatRange / formatDuration ----------------

    @Test
    fun `formatTime uses a 12 hour clock`() {
        assertEquals("12:00 AM", TimeUtils.formatTime(0))
        assertEquals("7:00 AM", TimeUtils.formatTime(7 * 60))
        assertEquals("12:00 PM", TimeUtils.formatTime(12 * 60))
        assertEquals("1:05 PM", TimeUtils.formatTime(13 * 60 + 5))
        assertEquals("11:59 PM", TimeUtils.formatTime(23 * 60 + 59))
    }

    @Test
    fun `formatRange shares the AM or PM when both ends match`() {
        assertEquals("7:00 – 11:00 AM", TimeUtils.formatRange(7 * 60, 11 * 60))
        assertEquals("1:00 – 5:00 PM", TimeUtils.formatRange(13 * 60, 17 * 60))
    }

    @Test
    fun `formatRange shows both when it crosses noon`() {
        assertEquals("10:00 AM – 1:00 PM", TimeUtils.formatRange(10 * 60, 13 * 60))
    }

    @Test
    fun `formatDuration reads naturally`() {
        assertEquals("19 min", TimeUtils.formatDuration(19))
        assertEquals("2 h", TimeUtils.formatDuration(120))
        assertEquals("2 h 10 min", TimeUtils.formatDuration(130))
    }

    @Test
    fun `formatDuration never goes negative`() {
        assertEquals("0 min", TimeUtils.formatDuration(-5))
    }

    // ---------------- deadlines ----------------

    @Test
    fun `daysUntil matches the offset used to create the deadline`() {
        for (days in -3..10) {
            assertEquals(days, TimeUtils.daysUntil(TimeUtils.dueMillisInDays(days)))
        }
    }

    @Test
    fun `dueLabel describes pending tasks`() {
        assertEquals("Due today", TimeUtils.dueLabel(TimeUtils.dueMillisInDays(0)))
        assertEquals("Due tomorrow", TimeUtils.dueLabel(TimeUtils.dueMillisInDays(1)))
        assertEquals("Overdue by 1 day", TimeUtils.dueLabel(TimeUtils.dueMillisInDays(-1)))
        assertEquals("Overdue by 3 days", TimeUtils.dueLabel(TimeUtils.dueMillisInDays(-3)))
    }

    @Test
    fun `dueLabel for a later date shows the date`() {
        val label = TimeUtils.dueLabel(TimeUtils.dueMillisInDays(5))

        assertTrue(label.startsWith("Due "))
        assertNotEquals("Due today", label)
        assertNotEquals("Due tomorrow", label)
    }

    @Test
    fun `dueLabel for a completed task is never overdue`() {
        val label = TimeUtils.dueLabel(TimeUtils.dueMillisInDays(-3), completed = true)

        assertTrue(label.startsWith("Due "))
        assertTrue(!label.contains("Overdue"))
    }

    // ---------------- date picker conversion ----------------

    private val dayMillis = 24L * 60L * 60L * 1000L

    @Test
    fun `picking today in the calendar means zero days`() {
        assertEquals(0, TimeUtils.daysFromTodayForUtcDate(TimeUtils.todayAsUtcMidnightMillis()))
    }

    @Test
    fun `picked dates convert to the right number of days from today`() {
        val today = TimeUtils.todayAsUtcMidnightMillis()

        for (days in 1..60) {
            assertEquals(days, TimeUtils.daysFromTodayForUtcDate(today + days * dayMillis))
        }
    }

    @Test
    fun `a picked date gives a deadline on that exact day`() {
        val today = TimeUtils.todayAsUtcMidnightMillis()
        val days = TimeUtils.daysFromTodayForUtcDate(today + 30 * dayMillis)

        assertEquals(30, TimeUtils.daysUntil(TimeUtils.dueMillisInDays(days)))
    }

    // ---------------- weekday / time of day ----------------

    @Test
    fun `weekDayOf maps Calendar days to WeekDay`() {
        fun millisOf(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
            Calendar.getInstance().apply {
                clear()
                set(year, month, day, hour, minute)
            }.timeInMillis

        assertEquals(WeekDay.FRIDAY, TimeUtils.weekDayOf(millisOf(2026, Calendar.DECEMBER, 4, 12, 0)))
        assertEquals(WeekDay.SATURDAY, TimeUtils.weekDayOf(millisOf(2026, Calendar.NOVEMBER, 21, 10, 35)))
        assertEquals(WeekDay.SUNDAY, TimeUtils.weekDayOf(millisOf(2026, Calendar.NOVEMBER, 22, 0, 0)))
        assertEquals(WeekDay.MONDAY, TimeUtils.weekDayOf(millisOf(2026, Calendar.NOVEMBER, 23, 23, 59)))
    }

    @Test
    fun `minutesOfDay returns minutes since midnight`() {
        val millis = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.NOVEMBER, 21, 10, 35)
        }.timeInMillis

        assertEquals(10 * 60 + 35, TimeUtils.minutesOfDay(millis))
    }
}
