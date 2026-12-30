package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.WeekDay
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetDeadlineWeeksUseCaseTest {

    private val getWeeks = GetDeadlineWeeksUseCase()

    private fun at(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply {
            clear()
            set(year, month, day, 12, 0)
        }.timeInMillis

    private val friday = at(2026, Calendar.DECEMBER, 4)
    private val sunday = at(2026, Calendar.DECEMBER, 6)
    private val monday = at(2026, Calendar.DECEMBER, 7)
    private val wednesdayAtYearEnd = at(2026, Calendar.DECEMBER, 30)

    @Test
    fun `returns the requested number of weeks with friendly titles`() {
        val weeks = getWeeks(weekCount = 4, nowMillis = friday)
        assertEquals(
            listOf("This week", "Next week", "In 2 weeks", "In 3 weeks"),
            weeks.map { it.title }
        )
    }

    @Test
    fun `this week starts today and ends on Sunday`() {
        val thisWeek = getWeeks(weekCount = 2, nowMillis = friday).first()
        assertEquals(listOf(WeekDay.FRIDAY, WeekDay.SATURDAY, WeekDay.SUNDAY), thisWeek.days.map { it.weekDay })
        assertEquals(listOf(0, 1, 2), thisWeek.days.map { it.daysFromToday })
    }

    @Test
    fun `later weeks are full Monday to Sunday weeks`() {
        val nextWeek = getWeeks(weekCount = 3, nowMillis = friday)[1]
        assertEquals(7, nextWeek.days.size)
        assertEquals(WeekDay.MONDAY, nextWeek.days.first().weekDay)
        assertEquals(WeekDay.SUNDAY, nextWeek.days.last().weekDay)
        assertEquals(3, nextWeek.days.first().daysFromToday)
        assertEquals(7, nextWeek.days.first().dayOfMonth)
    }

    @Test
    fun `third week starts ten days from a Friday`() {
        val week2 = getWeeks(weekCount = 3, nowMillis = friday)[2]
        assertEquals(10, week2.days.first().daysFromToday)
        assertEquals(14, week2.days.first().dayOfMonth)
    }

    @Test
    fun `on a Sunday this week has only today`() {
        val weeks = getWeeks(weekCount = 2, nowMillis = sunday)
        assertEquals(1, weeks[0].days.size)
        assertEquals(WeekDay.SUNDAY, weeks[0].days.single().weekDay)
        assertEquals(1, weeks[1].days.first().daysFromToday)
        assertEquals(WeekDay.MONDAY, weeks[1].days.first().weekDay)
    }

    @Test
    fun `on a Monday this week has all seven days`() {
        assertEquals(7, getWeeks(weekCount = 1, nowMillis = monday).single().days.size)
    }

    @Test
    fun `day numbers continue across a month and year change`() {
        val thisWeek = getWeeks(weekCount = 1, nowMillis = wednesdayAtYearEnd).single()
        assertEquals(listOf(30, 31, 1, 2, 3), thisWeek.days.map { it.dayOfMonth })
    }

    @Test
    fun `offsets are continuous with no gaps or repeats between weeks`() {
        val offsets = getWeeks(weekCount = 8, nowMillis = wednesdayAtYearEnd)
            .flatMap { week -> week.days.map { it.daysFromToday } }
        assertEquals((0 until offsets.size).toList(), offsets)
    }

    @Test
    fun `every day has a label and every week a range`() {
        getWeeks(weekCount = 3, nowMillis = friday).forEach { week ->
            assertTrue(week.rangeLabel.isNotBlank())
            week.days.forEach { assertTrue(it.label.isNotBlank()) }
        }
    }
}