package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.Task

/**
 * Applies the search box and the two filter rows.
 *
 * - query matches the title or the course code, ignoring case and surrounding spaces
 * - status ALL hides completed tasks when [showCompletedInAll] is false
 */
class FilterTasksUseCase {
    operator fun invoke(
        tasks: List<Task>,
        query: String,
        status: StatusFilter,
        priority: PriorityFilter,
        showCompletedInAll: Boolean
    ): List<Task> {
        val text = query.trim()

        return tasks.filter { task ->
            val matchesQuery = text.isEmpty() ||
                task.title.contains(text, ignoreCase = true) ||
                task.courseCode.contains(text, ignoreCase = true)

            val matchesPriority = priority.priority == null || task.priority == priority.priority

            val matchesStatus = when (status) {
                StatusFilter.ALL -> showCompletedInAll || !task.isCompleted
                StatusFilter.PENDING -> !task.isCompleted
                StatusFilter.COMPLETED -> task.isCompleted
            }

            matchesQuery && matchesPriority && matchesStatus
        }
    }
}
