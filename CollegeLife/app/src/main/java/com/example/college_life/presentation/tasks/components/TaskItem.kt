package com.example.college_life.presentation.tasks.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.ui.components.CLifeBadge
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.util.TimeUtils

/**
 * One assignment row: checkbox, title, "COURSE · due label" and a priority badge.
 * Pass [onDelete] to show the small remove button.
 */
@Composable
fun TaskItem(
    task: Task,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null
) {
    val overdue = !task.isCompleted && TimeUtils.daysUntil(task.dueMillis) < 0
    val meta = listOfNotNull(
        task.courseCode.takeIf { it.isNotBlank() },
        TimeUtils.dueLabel(task.dueMillis, completed = task.isCompleted)
    ).joinToString(" · ")

    CLifeCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() }
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            PriorityBadge(priority = task.priority)

            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Delete ${task.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** High = red tone, Medium = orange tone, Low = green tone. */
@Composable
fun PriorityBadge(
    priority: Priority,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    when (priority) {
        Priority.HIGH -> {
            container = colors.errorContainer
            content = colors.onErrorContainer
        }
        Priority.MEDIUM -> {
            container = colors.secondaryContainer
            content = colors.onSecondaryContainer
        }
        Priority.LOW -> {
            container = colors.primaryContainer
            content = colors.onPrimaryContainer
        }
    }

    CLifeBadge(
        text = priority.label,
        modifier = modifier,
        containerColor = container,
        contentColor = content
    )
}
