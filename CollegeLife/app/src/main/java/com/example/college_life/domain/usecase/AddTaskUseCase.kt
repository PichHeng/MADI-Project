package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository
import com.example.college_life.util.TimeUtils
import java.util.UUID

/**
 * Creates a task. Rules live here, not in the UI:
 * the title is trimmed and a blank title is rejected.
 *
 * @return true if the task was saved
 */
class AddTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(
        title: String,
        courseCode: String,
        priority: Priority,
        dueInDays: Int
    ): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return false

        repository.addTask(
            Task(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                courseCode = courseCode,
                dueMillis = TimeUtils.dueMillisInDays(dueInDays),
                priority = priority
            )
        )
        return true
    }
}
