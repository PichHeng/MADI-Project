package com.example.college_life.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.college_life.di.AppContainer
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository
import com.example.college_life.domain.usecase.AddTaskUseCase
import com.example.college_life.domain.usecase.ClearCompletedTasksUseCase
import com.example.college_life.domain.usecase.DeleteTaskUseCase
import com.example.college_life.domain.usecase.FilterTasksUseCase
import com.example.college_life.domain.usecase.GetUpcomingTasksUseCase
import com.example.college_life.domain.usecase.GetUrgentTasksUseCase
import com.example.college_life.domain.usecase.GroupTasksUseCase
import com.example.college_life.domain.usecase.RestoreTaskUseCase
import com.example.college_life.domain.usecase.ToggleTaskUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI ViewModel.
 *
 *   UI ──Intent──► onIntent ──► reducer.reduce(state, intent) ──► new TasksUiState ──► UI
 *                      └──► side work (database) ──► repository emits ──► TasksLoaded intent
 *                      └──► one-time Effects (snackbar) ──► UI
 *
 * Compared with plain MVVM there is one entry point (onIntent) and one state object, so
 * every change can be logged, replayed and unit-tested through the reducer.
 */
class TasksViewModel(
    private val repository: TaskRepository,
    private val reducer: TasksReducer,
    private val addTaskUseCase: AddTaskUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val restoreTaskUseCase: RestoreTaskUseCase,
    private val clearCompletedUseCase: ClearCompletedTasksUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TasksUiState())
    val state: StateFlow<TasksUiState> = _state.asStateFlow()

    private val _effects = Channel<TasksEffect>(Channel.BUFFERED)
    val effects: Flow<TasksEffect> = _effects.receiveAsFlow()

    /** Deleted tasks, newest last. "Undo" pops from the end (a stack). */
    private val deletedStack = ArrayDeque<Task>()

    init {
        // The database is the source of truth: every change arrives here as an intent.
        viewModelScope.launch {
            repository.observeTasks().collect { tasks ->
                onIntent(TasksIntent.TasksLoaded(tasks))
            }
        }
    }

    fun onIntent(intent: TasksIntent) {
        _state.update { current -> reducer.reduce(current, intent) }   // 1. new state
        performWork(intent)                                              // 2. side work
    }

    private fun performWork(intent: TasksIntent) {
        when (intent) {
            is TasksIntent.ToggleTask -> viewModelScope.launch {
                toggleTaskUseCase(intent.id)
            }

            is TasksIntent.AddTask -> viewModelScope.launch {
                val saved = addTaskUseCase(
                    intent.title, intent.courseCode, intent.priority, intent.dueInDays
                )
                if (saved) _effects.send(TasksEffect.ShowMessage("Task added"))
            }

            is TasksIntent.DeleteTask -> {
                val task = _state.value.tasks.firstOrNull { it.id == intent.id } ?: return
                viewModelScope.launch {
                    deleteTaskUseCase(task.id)
                    deletedStack.addLast(task)
                    _effects.send(TasksEffect.ShowUndo("Deleted \"${task.title}\""))
                }
            }

            TasksIntent.UndoDelete -> {
                val task = deletedStack.removeLastOrNull() ?: return
                viewModelScope.launch { restoreTaskUseCase(task) }
            }

            TasksIntent.ClearCompleted -> viewModelScope.launch {
                val removed = clearCompletedUseCase()
                if (removed > 0) {
                    val noun = if (removed == 1) "task" else "tasks"
                    _effects.send(TasksEffect.ShowMessage("Removed $removed completed $noun"))
                }
            }

            else -> Unit   // pure state changes were already handled by the reducer
        }
    }

    companion object {
        /** Builds the ViewModel with its dependencies (no DI library needed yet). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.taskRepository
                TasksViewModel(
                    repository = repository,
                    reducer = TasksReducer(
                        getUpcomingTasks = GetUpcomingTasksUseCase(),
                        getUrgentTasks = GetUrgentTasksUseCase(),
                        filterTasks = FilterTasksUseCase(),
                        groupTasks = GroupTasksUseCase()
                    ),
                    addTaskUseCase = AddTaskUseCase(repository),
                    toggleTaskUseCase = ToggleTaskUseCase(repository),
                    deleteTaskUseCase = DeleteTaskUseCase(repository),
                    restoreTaskUseCase = RestoreTaskUseCase(repository),
                    clearCompletedUseCase = ClearCompletedTasksUseCase(repository)
                )
            }
        }
    }
}
