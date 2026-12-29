package com.example.college_life.presentation.tasks.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.Priority
import com.example.college_life.ui.components.CLifeFilterChip

private val DueOptions = listOf(
    "Today" to 0,
    "Tomorrow" to 1,
    "In 3 days" to 3,
    "Next week" to 7
)

/**
 * "New task" dialog. Uses quick-pick chips for course, priority and deadline so it
 * stays simple (no date-picker needed yet).
 */
@Composable
fun AddTaskDialog(
    courses: List<Course>,
    onDismiss: () -> Unit,
    onConfirm: (title: String, courseCode: String, priority: Priority, dueInDays: Int) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var courseCode by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var dueInDays by rememberSaveable { mutableStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "New task",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier,
                    label = { Text("What do you need to do?") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )

                DialogLabel("Course")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CLifeFilterChip(
                        label = "General",
                        selected = courseCode.isEmpty(),
                        onClick = { courseCode = "" }
                    )
                    courses.forEach { course ->
                        CLifeFilterChip(
                            label = course.code,
                            selected = courseCode == course.code,
                            onClick = { courseCode = course.code }
                        )
                    }
                }

                DialogLabel("Priority")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Priority.values().forEach { option ->
                        CLifeFilterChip(
                            label = option.label,
                            selected = priority == option,
                            onClick = { priority = option }
                        )
                    }
                }

                DialogLabel("Deadline")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DueOptions.forEach { (label, days) ->
                        CLifeFilterChip(
                            label = label,
                            selected = dueInDays == days,
                            onClick = { dueInDays = days }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(title.trim(), courseCode, priority, dueInDays) },
                enabled = title.isNotBlank()
            ) {
                Text("Add task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DialogLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
