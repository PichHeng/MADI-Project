package com.example.college_life.data.repository

import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Temporary implementation that keeps tasks in memory.
 *
 * To move to Room later: write `RoomTaskRepository : TaskRepository` and change one line
 * in AppContainer. No use case, ViewModel or screen needs to change.
 */
class InMemoryTaskRepository(initial: List<Task>) : TaskRepository {

    private val tasks = MutableStateFlow(initial)

    override fun observeTasks(): Flow<List<Task>> = tasks.asStateFlow()

    override suspend fun getTask(id: String): Task? =
        tasks.value.firstOrNull { it.id == id }

    override suspend fun addTask(task: Task) {
        tasks.update { current -> listOf(task) + current }
    }

    override suspend fun updateTask(task: Task) {
        tasks.update { current -> current.map { if (it.id == task.id) task else it } }
    }

    override suspend fun deleteTask(id: String) {
        tasks.update { current -> current.filterNot { it.id == id } }
    }
}
