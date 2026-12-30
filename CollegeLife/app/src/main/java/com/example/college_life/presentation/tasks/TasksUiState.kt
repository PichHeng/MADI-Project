package com.example.college_life.presentation.tasks

import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.TaskSection

/**
 * The ONE state object the task screens draw from. Immutable: a new copy is created
 * for every change, by [TasksReducer].
 */
data class TasksUiState(
    val isLoading: Boolean = true,

    // ---- Source data and what the user chose ----
    val tasks: List<Task> = emptyList(),
    val query: String = "",
    val statusFilter: StatusFilter = StatusFilter.ALL,
    val priorityFilter: PriorityFilter = PriorityFilter.ANY,
    val showCompletedInAll: Boolean = true,
    val isAddDialogOpen: Boolean = false,
    /** Task whose checkbox was tapped and is waiting for "are you sure?". */
    val pendingToggleId: String? = null,

    // ---- Derived by the reducer, so screens need no logic ----
    /** Pending tasks, nearest deadline first (Home). */
    val upcoming: List<Task> = emptyList(),
    /** Pending tasks overdue or due within a day (Home heads-up). */
    val urgent: List<Task> = emptyList(),
    /** What the Tasks screen lists, after search and filters, grouped by deadline. */
    val sections: List<TaskSection> = emptyList(),
    val pendingCount: Int = 0,
    val completedCount: Int = 0
) {
    /** The task behind [pendingToggleId], or null when no confirmation is open. */
    val pendingToggleTask: Task?
        get() = pendingToggleId?.let { id -> tasks.firstOrNull { it.id == id } }

    val filtersActive: Boolean
        get() = query.isNotBlank() ||
            statusFilter != StatusFilter.ALL ||
            priorityFilter != PriorityFilter.ANY
}
