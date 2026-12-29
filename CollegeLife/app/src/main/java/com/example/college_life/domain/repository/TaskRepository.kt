package com.example.college_life.domain.repository

import com.example.college_life.domain.model.Task
import kotlinx.coroutines.flow.Flow

/**
 * Contract for task storage. The domain layer owns this interface;
 * the data layer implements it (in-memory now, Room later).
 *
 * Plain Kotlin only: no Android, no Compose, no Room here.
 */
interface TaskRepository {
    /** Emits the full list every time it changes. */
    fun observeTasks(): Flow<List<Task>>

    suspend fun getTask(id: String): Task?
    suspend fun addTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(id: String)
}
