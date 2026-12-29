package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.TaskGroup
import com.example.college_life.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupTasksUseCaseTest {

    private val group = GroupTasksUseCase()

    private fun task(
        id: String,
        dueInDays: Int,
        priority: Priority = Priority.MEDIUM,
        done: Boolean = false
    ) = Task(id, "Task $id", "", TimeUtils.dueMillisInDays(dueInDays), priority, done)

    private fun idsByGroup(tasks: List<Task>) =
        group(tasks).associate { it.group to it.tasks.map { t -> t.id } }

    @Test
    fun `no tasks gives no sections`() {
        assertTrue(group(emptyList()).isEmpty())
    }

    @Test
    fun `tasks land in the right section`() {
        val result = idsByGroup(
            listOf(
                task("overdue", -1),
                task("today", 0),
                task("tomorrow", 1),
                task("later", 20),
                task("done", 2, done = true)
            )
        )

        assertEquals(listOf("overdue"), result[TaskGroup.OVERDUE])
        assertEquals(listOf("today"), result[TaskGroup.TODAY])
        assertEquals(listOf("tomorrow"), result[TaskGroup.THIS_WEEK])
        assertEquals(listOf("later"), result[TaskGroup.LATER])
        assertEquals(listOf("done"), result[TaskGroup.COMPLETED])
    }

    @Test
    fun `seven days is this week and eight days is later`() {
        val result = idsByGroup(listOf(task("seven", 7), task("eight", 8)))

        assertEquals(listOf("seven"), result[TaskGroup.THIS_WEEK])
        assertEquals(listOf("eight"), result[TaskGroup.LATER])
    }

    @Test
    fun `empty sections are left out and order is fixed`() {
        val groups = group(listOf(task("done", 0, done = true), task("overdue", -3), task("later", 30)))
            .map { it.group }

        assertEquals(listOf(TaskGroup.OVERDUE, TaskGroup.LATER, TaskGroup.COMPLETED), groups)
    }

    @Test
    fun `pending section is ordered by deadline then priority`() {
        val section = group(
            listOf(
                task("c-low", 3, Priority.LOW),
                task("a", 2),
                task("c-high", 3, Priority.HIGH)
            )
        ).single()

        assertEquals(listOf("a", "c-high", "c-low"), section.tasks.map { it.id })
    }

    @Test
    fun `completed section shows the latest deadline first`() {
        val section = group(
            listOf(task("old", -5, done = true), task("new", 1, done = true))
        ).single()

        assertEquals(listOf("new", "old"), section.tasks.map { it.id })
    }
}
