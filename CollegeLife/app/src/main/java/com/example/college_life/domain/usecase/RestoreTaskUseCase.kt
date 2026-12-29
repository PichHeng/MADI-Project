package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository

/** Puts a previously deleted task back (used by "Undo"). */
class RestoreTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) = repository.addTask(task)
}
