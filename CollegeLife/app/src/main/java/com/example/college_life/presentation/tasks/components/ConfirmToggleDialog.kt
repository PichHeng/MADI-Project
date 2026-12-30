package com.example.college_life.presentation.tasks.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.college_life.domain.model.Task

/**
 * Asks before a task changes between pending and completed.
 * The wording depends on the direction: ticking (done) or unticking (back to pending).
 */
@Composable
fun ConfirmToggleDialog(
    task: Task,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val markingDone = !task.isCompleted

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (markingDone) "Mark as done?" else "Mark as not done?",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = if (markingDone) {
                    "\"${task.title}\" will be moved to Completed."
                } else {
                    "\"${task.title}\" will go back to your pending tasks."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(if (markingDone) "Mark as done" else "Mark as pending")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
