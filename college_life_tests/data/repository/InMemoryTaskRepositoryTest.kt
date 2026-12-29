package com.example.college_life.data.repository

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryTaskRepositoryTest {

    private fun task(id: String, title: String = "Task $id") = Task(
        id = id,
        title = title,
        courseCode = "",
        dueMillis = 0L,
        priority = Priority.MEDIUM
    )

    @Test
    fun `observeTasks emits the initial list`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a"), task("b")))

        assertEquals(listOf("a", "b"), repo.observeTasks().first().map { it.id })
    }

    @Test
    fun `addTask puts the new task first and observers see it`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a")))

        repo.addTask(task("new"))

        assertEquals(listOf("new", "a"), repo.observeTasks().first().map { it.id })
    }

    @Test
    fun `updateTask replaces the task with the same id`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a"), task("b")))

        repo.updateTask(task("b", title = "Renamed"))

        assertEquals("Renamed", repo.getTask("b")?.title)
        assertEquals("Task a", repo.getTask("a")?.title)
    }

    @Test
    fun `deleteTask removes the task`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a"), task("b")))

        repo.deleteTask("a")

        assertNull(repo.getTask("a"))
        assertEquals(listOf("b"), repo.observeTasks().first().map { it.id })
    }

    @Test
    fun `getTask returns null for an unknown id`() = runBlocking {
        assertNull(InMemoryTaskRepository(emptyList()).getTask("nope"))
    }
}
