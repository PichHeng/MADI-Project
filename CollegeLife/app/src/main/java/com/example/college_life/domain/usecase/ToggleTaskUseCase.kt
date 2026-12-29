package com.example.college_life.domain.usecase

import com.example.college_life.domain.repository.TaskRepository

/** Flips a task between pending and completed. Unknown ids are ignored. */
class ToggleTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String) {
        val task = repository.getTask(id) ?: return
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }
}
