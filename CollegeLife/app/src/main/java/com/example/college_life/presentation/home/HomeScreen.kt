package com.example.college_life.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.WeekDay
import com.example.college_life.presentation.home.components.ClassItem
import com.example.college_life.presentation.home.components.HomeHeader
import com.example.college_life.presentation.home.components.NoClassCard
import com.example.college_life.presentation.home.components.QuickActions
import com.example.college_life.presentation.home.components.TodayClassCard
import com.example.college_life.presentation.tasks.components.TaskItem
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.ui.components.CLifeSectionHeader
import com.example.college_life.util.TimeUtils
import kotlinx.coroutines.delay

/**
 * Home / dashboard:
 * greeting → today's classes → upcoming assignments → quick actions.
 */
@Composable
fun HomeScreen(
    studentName: String,
    courses: List<Course>,
    tasks: List<Task>,
    onToggleTask: (String) -> Unit,
    onAddTask: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Refresh once a minute so "Starts in 19 min" and the class list stay current.
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            now = System.currentTimeMillis()
        }
    }

    val today = TimeUtils.weekDayOf(now)
    val minutes = TimeUtils.minutesOfDay(now)

    val todayClasses = courses
        .filter { it.day == today }
        .sortedBy { it.startMinutes }

    val currentClass = todayClasses.firstOrNull {
        minutes >= it.startMinutes && minutes < it.endMinutes
    }
    val remainingClasses = todayClasses.filter { it.startMinutes > minutes }
    val heroClass = currentClass ?: remainingClasses.firstOrNull()
    val laterToday = remainingClasses.filter { it != heroClass }

    val upcomingTasks = tasks
        .filter { !it.isCompleted }
        .sortedWith(compareBy<Task> { it.dueMillis }.thenBy { it.priority.rank })
    val urgentTasks = upcomingTasks.filter { TimeUtils.daysUntil(it.dueMillis) <= 1 }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // ---- Greeting ----
        item {
            HomeHeader(studentName = studentName, nowMillis = now)
        }

        // ---- Today's classes ----
        item {
            when {
                currentClass != null -> TodayClassCard(
                    course = currentClass,
                    statusLabel = "Happening now",
                    countdown = "Ends in ${TimeUtils.formatDuration(currentClass.endMinutes - minutes)}"
                )

                heroClass != null -> TodayClassCard(
                    course = heroClass,
                    statusLabel = "Up next",
                    countdown = "Starts in ${TimeUtils.formatDuration(heroClass.startMinutes - minutes)}"
                )

                else -> {
                    val next = findNextClass(courses, today)
                    NoClassCard(
                        title = if (todayClasses.isEmpty()) "No classes today" else "Done for today",
                        message = if (next != null) {
                            val (day, course) = next
                            "Next up: ${course.name} on ${day.label} at " +
                                TimeUtils.formatTime(course.startMinutes)
                        } else {
                            "Enjoy your free time."
                        }
                    )
                }
            }
        }

        if (laterToday.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CLifeSectionHeader(
                        title = "Later today",
                        actionText = "Schedule",
                        onActionClick = onOpenSchedule
                    )
                    laterToday.forEach { course ->
                        ClassItem(course = course)
                    }
                }
            }
        }

        // ---- Upcoming assignments ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CLifeSectionHeader(
                    title = "Upcoming assignments",
                    actionText = "See all",
                    onActionClick = onOpenTasks
                )

                if (urgentTasks.isNotEmpty()) {
                    HeadsUpCard(urgentTasks = urgentTasks)
                }

                if (upcomingTasks.isEmpty()) {
                    CLifeCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "You're all caught up",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No pending assignments. Nice work!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    upcomingTasks.take(3).forEach { task ->
                        TaskItem(
                            task = task,
                            onToggle = { onToggleTask(task.id) }
                        )
                    }
                }
            }
        }

        // ---- Quick actions ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CLifeSectionHeader(title = "Quick actions")
                QuickActions(
                    onAddTask = onAddTask,
                    onOpenSchedule = onOpenSchedule,
                    onOpenCourses = onOpenCourses,
                    onOpenTasks = onOpenTasks
                )
            }
        }
    }
}

/** Orange reminder for anything due within a day (or already overdue). */
@Composable
private fun HeadsUpCard(urgentTasks: List<Task>) {
    val message = if (urgentTasks.size == 1) {
        val task = urgentTasks.first()
        "${task.title} is ${TimeUtils.dueLabel(task.dueMillis).replaceFirstChar { it.lowercase() }}."
    } else {
        "${urgentTasks.size} assignments are due within a day or overdue."
    }

    CLifeCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        borderColor = null
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "A little heads-up",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/** The first class on the next day that has one (looks up to a week ahead). */
private fun findNextClass(courses: List<Course>, today: WeekDay): Pair<WeekDay, Course>? {
    val days = WeekDay.values()
    for (offset in 1..7) {
        val day = days[(today.ordinal + offset) % days.size]
        val first = courses.filter { it.day == day }.minByOrNull { it.startMinutes }
        if (first != null) return day to first
    }
    return null
}
