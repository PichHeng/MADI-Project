package com.example.college_life.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CourseTest {

    private fun course(day: WeekDay, start: Int, end: Int) = Course(
        id = "c1",
        code = "ITE301",
        name = "Machine Learning",
        instructor = "Teacher",
        room = "ROOM T405",
        day = day,
        startMinutes = start,
        endMinutes = end,
        credits = 3,
        description = ""
    )

    @Test
    fun `schedule combines day and time range`() {
        assertEquals("Monday, 7:00 – 11:00 AM", course(WeekDay.MONDAY, 7 * 60, 11 * 60).schedule)
        assertEquals("Saturday, 1:00 – 5:00 PM", course(WeekDay.SATURDAY, 13 * 60, 17 * 60).schedule)
    }

    @Test
    fun `timeRange has no day`() {
        assertEquals("7:00 – 11:00 AM", course(WeekDay.MONDAY, 7 * 60, 11 * 60).timeRange)
    }
}
