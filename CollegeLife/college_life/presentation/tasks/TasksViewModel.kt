package com.example.college_life.presentation.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.college_life.di.AppContainer
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.repository.TaskRepository
import com.example.college_life.domain.usecase.AddTaskUseCase
import com.example.college_life.domain.usecase.DeleteTaskUseCase
import com.example.college_life.domain.usecase.GetUpcomingTasksUseCase
import com.example.college_life.domain.usecase.GetUrgentTasksUseCase
import com.example.college_life.domain.usecase.ToggleTaskUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything the task-related screens need to draw themselves. */
data class TasksUiState(
    /** True until the database has delivered its first list. */
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    /** Pending tasks, nearest deadline first (Home). */
    val upcoming: List<Task> = emptyList(),
    /** Pending tasks that are overdue or due within a day (Home heads-up). */
    val urgent: List<Task> = emptyList()
)

/**
 * MVVM: the ViewModel exposes ONE immutable [TasksUiState] and a few functions.
 * It never references a Composable, Activity or Context.
 *
 *   Repository (Flow) ─► map(use cases) ─► StateFlow<TasksUiState> ─► UI collects
 *   UI event ─► ViewModel function ─► use case ─► Repository ─► Flow emits again
 */
class TasksViewModel(
    repository: TaskRepository,
    getUpcomingTasks: GetUpcomingTasksUseCase,
    getUrgentTasks: GetUrgentTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    // Eagerly: start collecting immediately. Room answers asynchronously, so the first
    // value is the empty "loading" state.
    val state: StateFlow<TasksUiState> = repository.observeTasks()
        .map { tasks ->
            val upcoming = getUpcomingTasks(tasks)
            TasksUiState(
                isLoading = false,
                tasks = tasks,
                upcoming = upcoming,
                urgent = getUrgentTasks(upcoming)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = TasksUiState()
        )

    fun addTask(title: String, courseCode: String, priority: Priority, dueInDays: Int) {
        viewModelScope.launch { addTaskUseCase(title, courseCode, priority, dueInDays) }
    }

    fun toggleTask(id: String) {
        viewModelScope.launch { toggleTaskUseCase(id) }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch { deleteTaskUseCase(id) }
    }

    companion object {
        /** Builds the ViewModel with its dependencies (no DI library needed yet). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.taskRepository
                TasksViewModel(
                    repository = repository,
                    getUpcomingTasks = GetUpcomingTasksUseCase(),
                    getUrgentTasks = GetUrgentTasksUseCase(),
                    addTaskUseCase = AddTaskUseCase(repository),
                    toggleTaskUseCase = ToggleTaskUseCase(repository),
                    deleteTaskUseCase = DeleteTaskUseCase(repository)
                )
            }
        }
    }
}
