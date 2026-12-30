package com.example.college_life.presentation.tasks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.TaskGroup
import com.example.college_life.presentation.tasks.components.TaskItem
import com.example.college_life.ui.components.CLifeEmptyState
import com.example.college_life.ui.components.CLifeFilterChip
import com.example.college_life.ui.components.CLifeScreenHeader
import com.example.college_life.ui.components.CLifeSectionHeader

/**
 * MVI view: draws [state] and reports what the user did through [onIntent].
 * It contains no filtering, sorting or grouping logic any more.
 */
@Composable
fun TasksScreen(
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    // The text the user is typing stays local so the cursor never jumps; every change is
    // also reported as an intent, which keeps state.query in sync.
    var searchText by rememberSaveable { mutableStateOf(state.query) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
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
                    subtitle = "${state.pendingCount} pending · ${state.completedCount} completed"
                )

                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        onIntent(TasksIntent.SearchChanged(it))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search assignments or courses") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = {
                                searchText = ""
                                onIntent(TasksIntent.SearchChanged(""))
                            }) {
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
                            selected = state.statusFilter == option,
                            onClick = { onIntent(TasksIntent.StatusFilterChanged(option)) }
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
                            selected = state.priorityFilter == option,
                            onClick = { onIntent(TasksIntent.PriorityFilterChanged(option)) }
                        )
                    }
                }
            }
        }

        // ---- Empty state ----
        if (state.sections.isEmpty()) {
            item(key = "empty") {
                CLifeEmptyState(
                    icon = Icons.Filled.Assignment,
                    title = if (state.filtersActive) "No matching tasks" else "No tasks yet",
                    message = if (state.filtersActive) {
                        "Try a different search or filter."
                    } else {
                        "Tap the + button to add your first assignment."
                    }
                )
            }
        }

        // ---- Sections: Overdue → Today → This week → Later → Completed ----
        state.sections.forEach { section ->

            item(key = "group_${section.group.name}") {
                CLifeSectionHeader(
                    title = "${section.group.title} (${section.tasks.size})",
                    modifier = Modifier.padding(top = 6.dp),
                    actionText = if (section.group == TaskGroup.COMPLETED) "Clear" else null,
                    onActionClick = if (section.group == TaskGroup.COMPLETED) {
                        { onIntent(TasksIntent.ClearCompleted) }
                    } else {
                        null
                    }
                )
            }

            items(items = section.tasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onToggle = { onIntent(TasksIntent.RequestToggle(task.id)) },
                    onDelete = { onIntent(TasksIntent.DeleteTask(task.id)) }
                )
            }
        }
    }
}
