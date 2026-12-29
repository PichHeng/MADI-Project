package com.example.college_life.domain.usecase

import com.example.college_life.domain.repository.TaskRepository
import kotlinx.coroutines.flow.first

/** Deletes every completed task and returns how many were removed. */
class ClearCompletedTasksUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(): Int {
        val completed = repository.observeTasks().first().filter { it.isCompleted }
        completed.forEach { repository.deleteTask(it.id) }
        return completed.size
    }
}
