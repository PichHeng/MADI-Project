package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Task
import com.example.college_life.util.TimeUtils

/**
 * Business rule: a task is "urgent" when it is overdue or due within [maxDaysAhead] days.
 * Takes the already-upcoming (pending) list.
 */
class GetUrgentTasksUseCase(private val maxDaysAhead: Int = 1) {
    operator fun invoke(upcoming: List<Task>): List<Task> =
        upcoming.filter { TimeUtils.daysUntil(it.dueMillis) <= maxDaysAhead }
}
