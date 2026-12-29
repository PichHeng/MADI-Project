package com.example.college_life.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.college_life.data.sample.CourseSampleData
import com.example.college_life.data.sample.StudentSampleData
import com.example.college_life.data.sample.TaskSampleData
import com.example.college_life.domain.model.Task
import com.example.college_life.presentation.courses.CoursesScreen
import com.example.college_life.presentation.courses.CoursesView
import com.example.college_life.presentation.home.HomeScreen
import com.example.college_life.presentation.profile.ProfileScreen
import com.example.college_life.presentation.settings.UserSettings
import com.example.college_life.presentation.tasks.TasksScreen
import com.example.college_life.presentation.tasks.TasksState
import com.example.college_life.presentation.tasks.components.AddTaskDialog
import com.example.college_life.util.TimeUtils
import java.util.UUID

/**
 * The four main areas of C-Life. The weekly schedule lives inside Courses.
 */
enum class MainTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    COURSES("Courses", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    TASKS("Tasks", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun MainScreen(
    settings: UserSettings,
    onSettingsChange: (UserSettings) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var coursesView by rememberSaveable { mutableStateOf(CoursesView.ALL) }
    var showAddTask by rememberSaveable { mutableStateOf(false) }

    // Sample data for now. Later: ViewModel + repository.
    val tasksState = rememberSaveable(saver = TasksState.Saver) {
        TasksState(TaskSampleData.tasks())
    }
    val courses = CourseSampleData.courses
    val student = StudentSampleData.student
    val tasks: List<Task> = tasksState.tasks.toList()

    // Back from any other tab goes to Home first.
    BackHandler(enabled = selectedTab != MainTab.HOME) {
        selectedTab = MainTab.HOME
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    MainTab.values().forEach { tab ->
                        val selected = selectedTab == tab

                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {

                MainTab.HOME -> HomeScreen(
                    studentName = student.firstName,
                    courses = courses,
                    tasks = tasks,
                    onToggleTask = tasksState::toggle,
                    onAddTask = { showAddTask = true },
                    onOpenSchedule = {
                        coursesView = CoursesView.WEEKLY
                        selectedTab = MainTab.COURSES
                    },
                    onOpenCourses = {
                        coursesView = CoursesView.ALL
                        selectedTab = MainTab.COURSES
                    },
                    onOpenTasks = { selectedTab = MainTab.TASKS }
                )

                MainTab.COURSES -> CoursesScreen(
                    courses = courses,
                    tasks = tasks,
                    view = coursesView,
                    onViewChange = { coursesView = it },
                    onToggleTask = tasksState::toggle
                )

                MainTab.TASKS -> TasksScreen(
                    tasks = tasks,
                    showCompletedInAll = settings.showCompletedTasks,
                    onToggleTask = tasksState::toggle,
                    onDeleteTask = tasksState::remove,
                    onAddTaskClick = { showAddTask = true }
                )

                MainTab.PROFILE -> ProfileScreen(
                    profile = student,
                    settings = settings,
                    onSettingsChange = onSettingsChange,
                    courseCount = courses.size,
                    totalCredits = courses.sumOf { it.credits },
                    pendingTasks = tasks.count { !it.isCompleted }
                )
            }
        }
    }

    if (showAddTask) {
        AddTaskDialog(
            courses = courses,
            onDismiss = { showAddTask = false },
            onConfirm = { title, courseCode, priority, dueInDays ->
                tasksState.add(
                    Task(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        courseCode = courseCode,
                        dueMillis = TimeUtils.dueMillisInDays(dueInDays),
                        priority = priority
                    )
                )
                showAddTask = false
            }
        )
    }
}
