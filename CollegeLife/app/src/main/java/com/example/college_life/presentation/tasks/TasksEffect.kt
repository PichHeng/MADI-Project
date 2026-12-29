package com.example.college_life.presentation.tasks

/**
 * ONE-TIME events (a snackbar, navigation...). They are not state: if the screen is
 * recreated they must not show again, so they travel through a Channel, not through
 * TasksUiState.
 */
sealed interface TasksEffect {
    data class ShowMessage(val text: String) : TasksEffect

    /** A snackbar with an "Undo" button; Undo sends [TasksIntent.UndoDelete]. */
    data class ShowUndo(val text: String) : TasksEffect
}
