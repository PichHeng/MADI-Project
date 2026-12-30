package com.example.college_life.presentation.courses

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.WeekDay
import com.example.college_life.presentation.courses.components.CourseCard
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.ui.components.CLifeEmptyState
import com.example.college_life.ui.components.CLifeScreenHeader
import com.example.college_life.ui.components.CLifeSegmentedControl
import com.example.college_life.util.TimeUtils

enum class CoursesView(val label: String) {
    ALL("All courses"),
    WEEKLY("Weekly schedule")
}

/**
 * Courses area: course list, course details and the weekly schedule.
 * Details open in place; the system back button returns to the list.
 */
@Composable
fun CoursesScreen(
    courses: List<Course>,
    tasks: List<Task>,
    yearLabel: String,
    view: CoursesView,
    onViewChange: (CoursesView) -> Unit,
    onToggleTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCourse = courses.firstOrNull { it.id == selectedCourseId }

    if (selectedCourse != null) {
        BackHandler { selectedCourseId = null }

        CourseDetailScreen(
            course = selectedCourse,
            tasks = tasks.filter { it.courseCode == selectedCourse.code },
            onBack = { selectedCourseId = null },
            onToggleTask = onToggleTask,
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CLifeScreenHeader(
                title = "Courses",
                subtitle = "Your enrolled courses this semester",
                tag = yearLabel
            )

            CLifeSegmentedControl(
                options = CoursesView.values().map { it.label },
                selectedIndex = view.ordinal,
                onSelect = { onViewChange(CoursesView.values()[it]) }
            )
        }

        when (view) {
            CoursesView.ALL -> CourseList(
                courses = courses,
                onCourseClick = { selectedCourseId = it.id },
                modifier = Modifier.weight(1f)
            )

            CoursesView.WEEKLY -> WeeklySchedule(
                courses = courses,
                onCourseClick = { selectedCourseId = it.id },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// View courses
// ---------------------------------------------------------------------------

@Composable
private fun CourseList(
    courses: List<Course>,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCredits = courses.sumOf { it.credits }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "${courses.size} courses · $totalCredits credits",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(items = courses, key = { it.id }) { course ->
            CourseCard(
                course = course,
                onClick = { onCourseClick(course) }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Weekly schedule
// ---------------------------------------------------------------------------

@Composable
private fun WeeklySchedule(
    courses: List<Course>,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { TimeUtils.weekDayOf() }
    var selectedDay by rememberSaveable { mutableStateOf(today) }

    val sessions = courses
        .filter { it.day == selectedDay }
        .sortedBy { it.startMinutes }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaySelector(
                courses = courses,
                today = today,
                selectedDay = selectedDay,
                onSelect = { selectedDay = it }
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (selectedDay == today) "${selectedDay.label} · Today" else selectedDay.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = when (sessions.size) {
                        0 -> "No classes"
                        1 -> "1 class"
                        else -> "${sessions.size} classes"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (sessions.isEmpty()) {
            item {
                CLifeEmptyState(
                    icon = Icons.Filled.CalendarMonth,
                    title = "Nothing scheduled",
                    message = "Enjoy the free day, or use it to catch up on assignments."
                )
            }
        } else {
            items(items = sessions, key = { it.id }) { course ->
                SessionRow(
                    course = course,
                    onClick = { onCourseClick(course) }
                )
            }
        }
    }
}

/** Mon … Sun selector. A dot marks days that have classes; today has an outline. */
@Composable
private fun DaySelector(
    courses: List<Course>,
    today: WeekDay,
    selectedDay: WeekDay,
    onSelect: (WeekDay) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        WeekDay.values().forEach { day ->
            val selected = day == selectedDay
            val hasClasses = courses.any { it.day == day }
            val contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            selected -> Color.Transparent
                            day == today -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = MaterialTheme.shapes.small
                    )
                    .clickable { onSelect(day) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = day.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasClasses) {
                                if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.secondary
                            } else {
                                Color.Transparent
                            }
                        )
                )
            }
        }
    }
}

/** Start/end time on the left, course card on the right. */
@Composable
private fun SessionRow(
    course: Course,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.width(72.dp)) {
            Text(
                text = TimeUtils.formatTime(course.startMinutes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = TimeUtils.formatTime(course.endMinutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        CLifeCard(
            modifier = Modifier.weight(1f),
            onClick = onClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = course.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = course.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${course.room} · ${course.instructor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
