package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.WeekDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FindScheduleConflictsUseCaseTest {

    private val findConflicts = FindScheduleConflictsUseCase()

    private fun hours(h: Int, m: Int = 0) = h * 60 + m

    private fun course(id: String, day: WeekDay, start: Int, end: Int) = Course(
        id = id,
        code = id.uppercase(),
        name = "Course $id",
        instructor = "Teacher",
        room = "Room",
        day = day,
        startMinutes = start,
        endMinutes = end,
        credits = 3,
        description = ""
    )

    private fun idsOf(pairs: List<Pair<Course, Course>>) =
        pairs.map { it.first.id to it.second.id }

    @Test
    fun `no courses gives no conflicts`() {
        assertTrue(findConflicts(emptyList()).isEmpty())
    }

    @Test
    fun `back-to-back classes do not conflict`() {
        val result = findConflicts(
            listOf(
                course("a", WeekDay.MONDAY, hours(7), hours(10)),
                course("b", WeekDay.MONDAY, hours(10), hours(12))
            )
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun `overlapping classes on the same day conflict`() {
        val result = findConflicts(
            listOf(
                course("a", WeekDay.MONDAY, hours(7), hours(11)),
                course("b", WeekDay.MONDAY, hours(10), hours(13))
            )
        )

        assertEquals(listOf("a" to "b"), idsOf(result))
    }

    @Test
    fun `same time on different days does not conflict`() {
        val result = findConflicts(
            listOf(
                course("a", WeekDay.MONDAY, hours(7), hours(11)),
                course("b", WeekDay.TUESDAY, hours(7), hours(11))
            )
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun `order of the input does not matter`() {
        val result = findConflicts(
            listOf(
                course("late", WeekDay.FRIDAY, hours(10), hours(12)),
                course("early", WeekDay.FRIDAY, hours(9), hours(11))
            )
        )

        assertEquals(listOf("early" to "late"), idsOf(result))
    }

    /**
     * A 7–12, B 8–9, C 10–11: A overlaps both B and C even though B and C do not
     * overlap each other. Comparing only neighbours would miss A–C.
     */
    @Test
    fun `long class overlapping several shorter ones reports every pair`() {
        val result = findConflicts(
            listOf(
                course("a", WeekDay.SATURDAY, hours(7), hours(12)),
                course("b", WeekDay.SATURDAY, hours(8), hours(9)),
                course("c", WeekDay.SATURDAY, hours(10), hours(11))
            )
        )

        assertEquals(listOf("a" to "b", "a" to "c"), idsOf(result))
    }

    @Test
    fun `identical time slots conflict`() {
        val result = findConflicts(
            listOf(
                course("a", WeekDay.THURSDAY, hours(7), hours(11)),
                course("b", WeekDay.THURSDAY, hours(7), hours(11))
            )
        )

        assertEquals(1, result.size)
    }
}
