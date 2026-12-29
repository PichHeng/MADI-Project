package com.example.college_life.domain.usecase

import com.example.college_life.domain.repository.TaskRepository

class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: String) = repository.deleteTask(id)
}
