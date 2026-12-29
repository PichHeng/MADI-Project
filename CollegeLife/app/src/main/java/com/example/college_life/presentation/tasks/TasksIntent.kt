package com.example.college_life.presentation.tasks

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.Task

/**
 * Everything that can HAPPEN on the task screens. The UI never changes state itself:
 * it describes what happened by sending one of these to `TasksViewModel.onIntent`.
 */
sealed interface TasksIntent {

    // ---- Internal: the database delivered a new list (sent by the ViewModel itself) ----
    data class TasksLoaded(val tasks: List<Task>) : TasksIntent

    // ---- Search and filters ----
    data class SearchChanged(val query: String) : TasksIntent
    data class StatusFilterChanged(val filter: StatusFilter) : TasksIntent
    data class PriorityFilterChanged(val filter: PriorityFilter) : TasksIntent
    data class ShowCompletedInAllChanged(val show: Boolean) : TasksIntent

    // ---- Add-task dialog ----
    object OpenAddDialog : TasksIntent
    object DismissAddDialog : TasksIntent
    data class AddTask(
        val title: String,
        val courseCode: String,
        val priority: Priority,
        val dueInDays: Int
    ) : TasksIntent

    // ---- Changing tasks ----
    data class ToggleTask(val id: String) : TasksIntent
    data class DeleteTask(val id: String) : TasksIntent
    object UndoDelete : TasksIntent
    object ClearCompleted : TasksIntent
}
