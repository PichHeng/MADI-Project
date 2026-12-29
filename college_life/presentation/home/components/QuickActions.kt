package com.example.college_life.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.ui.components.CLifeIconBadge

/** Four shortcut tiles: Add task, Schedule, Courses, Tasks. */
@Composable
fun QuickActions(
    onAddTask: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionTile(
            icon = Icons.Filled.Add,
            label = "Add task",
            onClick = onAddTask,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon = Icons.Filled.CalendarMonth,
            label = "Schedule",
            onClick = onOpenSchedule,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon = Icons.Filled.MenuBook,
            label = "Courses",
            onClick = onOpenCourses,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon = Icons.Filled.Assignment,
            label = "Tasks",
            onClick = onOpenTasks,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CLifeCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CLifeIconBadge(icon = icon, size = 44.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
