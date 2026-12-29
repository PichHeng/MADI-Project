package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetUpcomingTasksUseCaseTest {

    private val getUpcoming = GetUpcomingTasksUseCase()

    private fun task(
        id: String,
        dueInDays: Int,
        priority: Priority = Priority.MEDIUM,
        done: Boolean = false
    ) = Task(
        id = id,
        title = "Task $id",
        courseCode = "ITE301",
        dueMillis = TimeUtils.dueMillisInDays(dueInDays),
        priority = priority,
        isCompleted = done
    )

    @Test
    fun `empty list gives empty result`() {
        assertTrue(getUpcoming(emptyList()).isEmpty())
    }

    @Test
    fun `completed tasks are excluded`() {
        val result = getUpcoming(listOf(task("a", 1), task("b", 2, done = true)))

        assertEquals(listOf("a"), result.map { it.id })
    }

    @Test
    fun `nearest deadline comes first`() {
        val result = getUpcoming(listOf(task("late", 9), task("soon", 1), task("mid", 4)))

        assertEquals(listOf("soon", "mid", "late"), result.map { it.id })
    }

    @Test
    fun `overdue tasks come before future tasks`() {
        val result = getUpcoming(listOf(task("future", 2), task("overdue", -1)))

        assertEquals(listOf("overdue", "future"), result.map { it.id })
    }

    @Test
    fun `same deadline is ordered by higher priority first`() {
        val result = getUpcoming(
            listOf(
                task("low", 2, Priority.LOW),
                task("high", 2, Priority.HIGH),
                task("medium", 2, Priority.MEDIUM)
            )
        )

        assertEquals(listOf("high", "medium", "low"), result.map { it.id })
    }
}
