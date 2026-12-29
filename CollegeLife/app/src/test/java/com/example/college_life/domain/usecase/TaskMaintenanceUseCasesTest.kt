package com.example.college_life.domain.usecase

import com.example.college_life.data.repository.InMemoryTaskRepository
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskMaintenanceUseCasesTest {

    private fun task(id: String, done: Boolean) =
        Task(id, "Task $id", "", 0L, Priority.MEDIUM, isCompleted = done)

    private fun idsOf(repo: InMemoryTaskRepository): List<String> =
        runBlocking { repo.observeTasks().first().map { it.id } }

    @Test
    fun `clear completed removes only completed tasks and returns the count`() = runBlocking {
        val repo = InMemoryTaskRepository(
            listOf(task("a", false), task("b", true), task("c", true), task("d", false))
        )

        val removed = ClearCompletedTasksUseCase(repo)()

        assertEquals(2, removed)
        assertEquals(listOf("a", "d"), idsOf(repo))
    }

    @Test
    fun `clear completed with nothing to clear returns zero`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a", false)))

        assertEquals(0, ClearCompletedTasksUseCase(repo)())
        assertEquals(listOf("a"), idsOf(repo))
    }

    @Test
    fun `restore puts a deleted task back`() = runBlocking {
        val repo = InMemoryTaskRepository(listOf(task("a", false)))
        val removed = task("b", false)

        RestoreTaskUseCase(repo)(removed)

        assertEquals(setOf("a", "b"), idsOf(repo).toSet())
    }

    @Test
    fun `delete then restore returns the same task`() = runBlocking {
        val original = task("a", true)
        val repo = InMemoryTaskRepository(listOf(original))

        DeleteTaskUseCase(repo)("a")
        assertEquals(emptyList<String>(), idsOf(repo))

        RestoreTaskUseCase(repo)(original)
        assertEquals(original, repo.getTask("a"))
    }
}
