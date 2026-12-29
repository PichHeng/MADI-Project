package com.example.college_life.presentation.courses

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.Task
import com.example.college_life.presentation.tasks.components.TaskItem
import com.example.college_life.ui.components.CLifeBadge
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.ui.components.CLifeInfoRow
import com.example.college_life.ui.components.CLifeSectionHeader

@Composable
fun CourseDetailScreen(
    course: Course,
    tasks: List<Task>,
    onBack: () -> Unit,
    onToggleTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pending = tasks.count { !it.isCompleted }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // ---- Back + title ----
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back to courses",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Course details",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // ---- Hero ----
        item {
            CLifeCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                borderColor = null
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CLifeBadge(
                            text = course.code,
                            containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${course.credits} Credits",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = course.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = course.instructor,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // ---- Key facts ----
        item {
            CLifeCard(modifier = Modifier.fillMaxWidth()) {
                CLifeInfoRow(
                    icon = Icons.Filled.Person,
                    label = "Instructor",
                    value = course.instructor
                )
                Divider()
                CLifeInfoRow(
                    icon = Icons.Filled.CalendarMonth,
                    label = "Schedule",
                    value = course.schedule
                )
                Divider()
                CLifeInfoRow(
                    icon = Icons.Filled.LocationOn,
                    label = "Location",
                    value = course.room
                )
            }
        }

        // ---- About ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CLifeSectionHeader(title = "About this course")
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---- Assignments for this course ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CLifeSectionHeader(title = "Assignments")
                Text(
                    text = if (tasks.isEmpty()) {
                        "Nothing assigned yet."
                    } else {
                        "$pending pending · ${tasks.size - pending} completed"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(items = tasks.sortedBy { it.isCompleted }, key = { it.id }) { task ->
            TaskItem(
                task = task,
                onToggle = { onToggleTask(task.id) }
            )
        }
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
