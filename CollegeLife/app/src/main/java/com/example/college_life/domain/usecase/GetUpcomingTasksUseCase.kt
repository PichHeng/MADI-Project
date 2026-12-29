package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Task

/**
 * Business rule: "upcoming" = not completed, nearest deadline first,
 * higher priority first when deadlines are equal.
 *
 * Pure function of its input, so it is trivial to unit test.
 */
class GetUpcomingTasksUseCase {
    operator fun invoke(tasks: List<Task>): List<Task> =
        tasks
            .filter { !it.isCompleted }
            .sortedWith(compareBy<Task> { it.dueMillis }.thenBy { it.priority.rank })
}
