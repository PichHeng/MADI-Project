package com.example.college_life.domain.usecase

import com.example.college_life.data.repository.InMemoryTaskRepository
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.util.TimeUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for the use cases that change data. They run against InMemoryTaskRepository,
 * which works as a fake because the use cases only know the TaskRepository interface.
 */
class TaskWriteUseCasesTest {

    private fun existing(id: String, done: Boolean = false) = Task(
        id = id,
        title = "Existing $id",
        courseCode = "ITE301",
        dueMillis = TimeUtils.dueMillisInDays(3),
        priority = Priority.LOW,
        isCompleted = done
    )

    private fun tasksOf(repo: InMemoryTaskRepository): List<Task> =
        runBlocking { repo.observeTasks().first() }

    // ---------------- AddTaskUseCase ----------------

    @Test
    fun `blank title is rejected and nothing is saved`() = runBlocking {
        val repo = InMemoryTaskRepository(emptyList())

        val saved = AddTaskUseCase(repo)("   ", "ITE301", Priority.HIGH, 1)

        assertFalse(saved)
        assertTrue(tasksOf(repo).isEmpty())
    }

    @Test
    fun `title is trimmed and fields are stored`() = runBlocking {
        val repo = InMemoryTaskRepository(emptyList())

        val saved = AddTaskUseCase(repo)("  Write report  ", "ITE306", Priority.HIGH, 2)

        val task = tasksOf(repo).single()
        assertTrue(saved)
        assertEquals("Write report", task.title)
        assertEquals("ITE306", task.courseCode)
        assertEquals(Priority.HIGH, task.priority)
        assertFalse(task.isCompleted)
        assertTrue(task.id.isNotBlank())
        assertEquals(2, TimeUtils.daysUntil(task.dueMillis))
    }

    @Test
    fun `new task is added at the front of the list`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(existing("old")))

        AddTaskUseCase(repo)("Newest", "", Priority.MEDIUM, 0)

        assertEquals("Newest", tasksOf(repo).first().title)
        assertEquals(2, tasksOf(repo).size)
    }

    // ---------------- ToggleTaskUseCase ----------------

    @Test
    fun `toggle flips pending to completed and back`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(existing("a")))
        val toggle = ToggleTaskUseCase(repo)

        toggle("a")
        assertTrue(tasksOf(repo).single().isCompleted)

        toggle("a")
        assertFalse(tasksOf(repo).single().isCompleted)
    }

    @Test
    fun `toggle only changes the requested task`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(existing("a"), existing("b")))

        ToggleTaskUseCase(repo)("b")

        val byId = tasksOf(repo).associateBy { it.id }
        assertFalse(byId.getValue("a").isCompleted)
        assertTrue(byId.getValue("b").isCompleted)
    }

    @Test
    fun `toggle with unknown id changes nothing`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(existing("a")))

        ToggleTaskUseCase(repo)("missing")

        assertFalse(tasksOf(repo).single().isCompleted)
    }

    // ---------------- DeleteTaskUseCase ----------------

    @Test
    fun `delete removes only the requested task`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(existing("a"), existing("b")))

        DeleteTaskUseCase(repo)("a")

        assertEquals(listOf("b"), tasksOf(repo).map { it.id })
    }
}
