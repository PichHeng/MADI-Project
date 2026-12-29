package com.example.college_life.presentation.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.presentation.tasks.components.TaskItem
import com.example.college_life.ui.components.CLifeEmptyState
import com.example.college_life.ui.components.CLifeFilterChip
import com.example.college_life.ui.components.CLifeScreenHeader
import com.example.college_life.ui.components.CLifeSectionHeader
import com.example.college_life.util.TimeUtils

enum class StatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

enum class PriorityFilter(val label: String, val priority: Priority?) {
    ANY("Any priority", null),
    HIGH("High", Priority.HIGH),
    MEDIUM("Medium", Priority.MEDIUM),
    LOW("Low", Priority.LOW)
}

private enum class TaskGroup(val title: String) {
    OVERDUE("Overdue"),
    TODAY("Today"),
    THIS_WEEK("This week"),
    LATER("Later"),
    COMPLETED("Completed")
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

@Composable
fun TasksScreen(
    tasks: List<Task>,
    showCompletedInAll: Boolean,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf(StatusFilter.ALL) }
    var priorityFilter by rememberSaveable { mutableStateOf(PriorityFilter.ANY) }

    val pendingCount = tasks.count { !it.isCompleted }
    val completedCount = tasks.size - pendingCount

    val trimmedQuery = query.trim()
    val filtered = tasks.filter { task ->
        val matchesQuery = trimmedQuery.isEmpty() ||
            task.title.contains(trimmedQuery, ignoreCase = true) ||
            task.courseCode.contains(trimmedQuery, ignoreCase = true)

        val matchesPriority = priorityFilter.priority == null ||
            task.priority == priorityFilter.priority

        val matchesStatus = when (statusFilter) {
            StatusFilter.ALL -> showCompletedInAll || !task.isCompleted
            StatusFilter.PENDING -> !task.isCompleted
            StatusFilter.COMPLETED -> task.isCompleted
        }

        matchesQuery && matchesPriority && matchesStatus
    }

    val grouped = filtered.groupBy { groupOf(it) }
    val filtersActive = trimmedQuery.isNotEmpty() ||
        statusFilter != StatusFilter.ALL ||
        priorityFilter != PriorityFilter.ANY

    Box(modifier = modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 96.dp // keeps the last item clear of the + button
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // ---- Header, search and filters ----
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    CLifeScreenHeader(
                        title = "Tasks",
                        subtitle = "$pendingCount pending · $completedCount completed"
                    )

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search assignments or courses") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusFilter.values().forEach { option ->
                            CLifeFilterChip(
                                label = option.label,
                                selected = statusFilter == option,
                                onClick = { statusFilter = option }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PriorityFilter.values().forEach { option ->
                            CLifeFilterChip(
                                label = option.label,
                                selected = priorityFilter == option,
                                onClick = { priorityFilter = option }
                            )
                        }
                    }
                }
            }

            // ---- Empty state ----
            if (filtered.isEmpty()) {
                item(key = "empty") {
                    CLifeEmptyState(
                        icon = Icons.Filled.Assignment,
                        title = if (filtersActive) "No matching tasks" else "No tasks yet",
                        message = if (filtersActive) {
                            "Try a different search or filter."
                        } else {
                            "Tap the + button to add your first assignment."
                        }
                    )
                }
            }

            // ---- Groups: Overdue → Today → This week → Later → Completed ----
            TaskGroup.values().forEach { group ->
                val groupTasks = grouped[group].orEmpty()
                if (groupTasks.isNotEmpty()) {

                    val sorted = if (group == TaskGroup.COMPLETED) {
                        groupTasks.sortedByDescending { it.dueMillis }
                    } else {
                        groupTasks.sortedWith(
                            compareBy<Task> { it.dueMillis }.thenBy { it.priority.rank }
                        )
                    }

                    item(key = "group_${group.name}") {
                        Column {
                            Spacer(modifier = Modifier.height(6.dp))
                            CLifeSectionHeader(
                                title = "${group.title} (${sorted.size})"
                            )
                        }
                    }

                    items(items = sorted, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onToggle = { onToggleTask(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddTaskClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Add task")
        }
    }
}
