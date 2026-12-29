package com.example.college_life.data.repository

import com.example.college_life.data.local.TaskDao
import com.example.college_life.data.local.toDomain
import com.example.college_life.data.local.toEntity
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * TaskRepository backed by Room. This is the ONLY class that knows both the domain
 * `Task` and the database `TaskEntity`: it converts between them.
 *
 * The use cases, ViewModel and screens did not change when this replaced
 * InMemoryTaskRepository; that is the point of the TaskRepository interface.
 */
class RoomTaskRepository(private val dao: TaskDao) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTask(id: String): Task? = dao.getById(id)?.toDomain()

    override suspend fun addTask(task: Task) = dao.upsert(task.toEntity())

    override suspend fun updateTask(task: Task) = dao.upsert(task.toEntity())

    override suspend fun deleteTask(id: String) = dao.deleteById(id)
}
