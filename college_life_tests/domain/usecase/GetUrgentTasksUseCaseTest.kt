package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class GetUrgentTasksUseCaseTest {

    private fun task(id: String, dueInDays: Int) = Task(
        id = id,
        title = "Task $id",
        courseCode = "",
        dueMillis = TimeUtils.dueMillisInDays(dueInDays),
        priority = Priority.MEDIUM
    )

    @Test
    fun `overdue, today and tomorrow are urgent by default`() {
        val upcoming = listOf(task("overdue", -2), task("today", 0), task("tomorrow", 1))

        val result = GetUrgentTasksUseCase()(upcoming)

        assertEquals(listOf("overdue", "today", "tomorrow"), result.map { it.id })
    }

    @Test
    fun `two days away is not urgent by default`() {
        val result = GetUrgentTasksUseCase()(listOf(task("later", 2)))

        assertEquals(emptyList<Task>(), result)
    }

    @Test
    fun `window can be widened`() {
        val upcoming = listOf(task("three", 3), task("four", 4))

        val result = GetUrgentTasksUseCase(maxDaysAhead = 3)(upcoming)

        assertEquals(listOf("three"), result.map { it.id })
    }

    @Test
    fun `input order is preserved`() {
        val upcoming = listOf(task("b", 1), task("a", 0))

        val result = GetUrgentTasksUseCase()(upcoming)

        assertEquals(listOf("b", "a"), result.map { it.id })
    }
}
