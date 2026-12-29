package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.TaskGroup
import com.example.college_life.domain.model.TaskSection
import com.example.college_life.util.TimeUtils

/**
 * Splits tasks into Overdue / Today / This week / Later / Completed sections.
 *
 * - empty sections are left out
 * - pending sections: nearest deadline first, then higher priority first
 * - completed section: most recent deadline first
 */
class GroupTasksUseCase {

    operator fun invoke(tasks: List<Task>): List<TaskSection> {
        val grouped = tasks.groupBy { groupOf(it) }

        return TaskGroup.values().mapNotNull { group ->
            val groupTasks = grouped[group].orEmpty()
            if (groupTasks.isEmpty()) {
                null
            } else {
                val sorted = if (group == TaskGroup.COMPLETED) {
                    groupTasks.sortedByDescending { it.dueMillis }
                } else {
                    groupTasks.sortedWith(
                        compareBy<Task> { it.dueMillis }.thenBy { it.priority.rank }
                    )
                }
                TaskSection(group, sorted)
            }
        }
    }

    private fun groupOf(task: Task): TaskGroup {
        if (task.isCompleted) return TaskGroup.COMPLETED
        val days = TimeUtils.daysUntil(task.dueMillis)
        return when {
            days < 0 -> TaskGroup.OVERDUE
            days == 0 -> TaskGroup.TODAY
            days <= 7 -> TaskGroup.THIS_WEEK
            else -> TaskGroup.LATER
        }
    }
}
