package com.example.college_life.presentation.tasks

import com.example.college_life.domain.usecase.FilterTasksUseCase
import com.example.college_life.domain.usecase.GetUpcomingTasksUseCase
import com.example.college_life.domain.usecase.GetUrgentTasksUseCase
import com.example.college_life.domain.usecase.GroupTasksUseCase

/**
 * The heart of MVI: a PURE function  (oldState, intent) -> newState.
 *
 * - no coroutines, no repository, no Android: same input always gives the same output
 * - intents that only cause work (toggle, delete, undo...) leave the state untouched here;
 *   the ViewModel performs that work and the database emits a new list afterwards
 */
class TasksReducer(
    private val getUpcomingTasks: GetUpcomingTasksUseCase,
    private val getUrgentTasks: GetUrgentTasksUseCase,
    private val filterTasks: FilterTasksUseCase,
    private val groupTasks: GroupTasksUseCase
) {

    fun reduce(state: TasksUiState, intent: TasksIntent): TasksUiState = when (intent) {

        is TasksIntent.TasksLoaded ->
            state.copy(isLoading = false, tasks = intent.tasks).derived()

        is TasksIntent.SearchChanged ->
            state.copy(query = intent.query).derived()

        is TasksIntent.StatusFilterChanged ->
            state.copy(statusFilter = intent.filter).derived()

        is TasksIntent.PriorityFilterChanged ->
            state.copy(priorityFilter = intent.filter).derived()

        is TasksIntent.ShowCompletedInAllChanged ->
            state.copy(showCompletedInAll = intent.show).derived()

        TasksIntent.OpenAddDialog -> state.copy(isAddDialogOpen = true)
        TasksIntent.DismissAddDialog -> state.copy(isAddDialogOpen = false)
        is TasksIntent.AddTask -> state.copy(isAddDialogOpen = false)

        // Work only: handled by the ViewModel.
        is TasksIntent.ToggleTask,
        is TasksIntent.DeleteTask,
        TasksIntent.UndoDelete,
        TasksIntent.ClearCompleted -> state
    }

    /** Recalculates everything that depends on tasks, search, filters or settings. */
    private fun TasksUiState.derived(): TasksUiState {
        val upcoming = getUpcomingTasks(tasks)
        val visible = filterTasks(tasks, query, statusFilter, priorityFilter, showCompletedInAll)

        return copy(
            upcoming = upcoming,
            urgent = getUrgentTasks(upcoming),
            sections = groupTasks(visible),
            pendingCount = upcoming.size,
            completedCount = tasks.size - upcoming.size
        )
    }
}
