package com.example.college_life.presentation.tasks.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.Priority
import com.example.college_life.ui.components.CLifeFilterChip
import com.example.college_life.util.TimeUtils

private val QuickDueOptions = listOf(
    "Today" to 0,
    "Tomorrow" to 1,
    "In 3 days" to 3,
    "Next week" to 7
)

private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

/**
 * "New task" dialog.
 *
 * - Course chips show the course NAME (the code is still what gets saved).
 * - Deadline: quick chips for the next week, and "Pick a date" (calendar) for anything later.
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

    // Set only when the deadline was chosen in the calendar; null while a quick chip is used.
    var pickedDays by rememberSaveable { mutableStateOf<Int?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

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
                            label = course.name,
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
                    QuickDueOptions.forEach { (label, days) ->
                        CLifeFilterChip(
                            label = label,
                            selected = pickedDays == null && dueInDays == days,
                            onClick = {
                                dueInDays = days
                                pickedDays = null
                            }
                        )
                    }
                    CLifeFilterChip(
                        label = pickedDays
                            ?.let { TimeUtils.formatDueDate(TimeUtils.dueMillisInDays(it)) }
                            ?: "Pick a date",
                        selected = pickedDays != null,
                        onClick = { showDatePicker = true }
                    )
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

    if (showDatePicker) {
        DueDatePickerDialog(
            initialDays = pickedDays,
            onDismiss = { showDatePicker = false },
            onPicked = { days ->
                dueInDays = days
                pickedDays = days
                showDatePicker = false
            }
        )
    }
}

/** Calendar for deadlines beyond the quick options. Past dates cannot be chosen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePickerDialog(
    initialDays: Int?,
    onDismiss: () -> Unit,
    onPicked: (Int) -> Unit
) {
    val todayUtc = remember { TimeUtils.todayAsUtcMidnightMillis() }

    val pickerState = rememberDatePickerState(
        // Start on the first day AFTER the quick options (a week from now + 1).
        initialSelectedDateMillis = todayUtc + (initialDays ?: 8) * DAY_MILLIS,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayUtc
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { onPicked(TimeUtils.daysFromTodayForUtcDate(it)) }
                },
                enabled = pickerState.selectedDateMillis != null
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
private fun DialogLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
