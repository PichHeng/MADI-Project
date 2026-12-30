package com.example.college_life.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.college_life.data.sample.CourseSampleData
import com.example.college_life.data.sample.StudentSampleData
import com.example.college_life.presentation.courses.CoursesScreen
import com.example.college_life.presentation.courses.CoursesView
import com.example.college_life.presentation.home.HomeScreen
import com.example.college_life.presentation.profile.ProfileScreen
import com.example.college_life.presentation.settings.UserSettings
import com.example.college_life.presentation.tasks.TasksEffect
import com.example.college_life.presentation.tasks.TasksIntent
import com.example.college_life.presentation.tasks.TasksScreen
import com.example.college_life.presentation.tasks.TasksViewModel
import com.example.college_life.presentation.tasks.components.AddTaskDialog
import com.example.college_life.presentation.tasks.components.ConfirmToggleDialog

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

    // MVI: one ViewModel, one state, one entry point (onIntent).
    val tasksViewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)
    val tasksUi by tasksViewModel.state.collectAsState()

    val courses = CourseSampleData.courses
    val student = StudentSampleData.student
    val tasks = tasksUi.tasks
    val onIntent = tasksViewModel::onIntent

    val snackbarHostState = remember { SnackbarHostState() }

    // The "show completed in All" preference lives in settings; tell the ViewModel when it changes.
    LaunchedEffect(settings.showCompletedTasks) {
        onIntent(TasksIntent.ShowCompletedInAllChanged(settings.showCompletedTasks))
    }

    // One-time effects (snackbars). Undo sends an intent back.
    LaunchedEffect(tasksViewModel) {
        tasksViewModel.effects.collect { effect ->
            when (effect) {
                is TasksEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.text)
                }
                is TasksEffect.ShowUndo -> {
                    val result = snackbarHostState.showSnackbar(
                        message = effect.text,
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onIntent(TasksIntent.UndoDelete)
                    }
                }
            }
        }
    }

    // Back from any other tab goes to Home first.
    BackHandler(enabled = selectedTab != MainTab.HOME) {
        selectedTab = MainTab.HOME
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (selectedTab == MainTab.TASKS && !tasksUi.isLoading) {
                FloatingActionButton(
                    onClick = { onIntent(TasksIntent.OpenAddDialog) },
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add task")
                }
            }
        },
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
            if (tasksUi.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else when (selectedTab) {

                MainTab.HOME -> HomeScreen(
                    studentName = student.firstName,
                    courses = courses,
                    upcomingTasks = tasksUi.upcoming,
                    urgentTasks = tasksUi.urgent,
                    onToggleTask = { onIntent(TasksIntent.RequestToggle(it)) },
                    onAddTask = { onIntent(TasksIntent.OpenAddDialog) },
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
                    yearLabel = student.yearLabel,
                    view = coursesView,
                    onViewChange = { coursesView = it },
                    onToggleTask = { onIntent(TasksIntent.RequestToggle(it)) }
                )

                MainTab.TASKS -> TasksScreen(
                    state = tasksUi,
                    onIntent = onIntent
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

    // "Are you sure?" for ticking AND unticking, from Home, Tasks and Course details.
    tasksUi.pendingToggleTask?.let { task ->
        ConfirmToggleDialog(
            task = task,
            onConfirm = { onIntent(TasksIntent.ToggleTask(task.id)) },
            onDismiss = { onIntent(TasksIntent.DismissToggleConfirm) }
        )
    }

    if (tasksUi.isAddDialogOpen) {
        AddTaskDialog(
            courses = courses,
            onDismiss = { onIntent(TasksIntent.DismissAddDialog) },
            onConfirm = { title, courseCode, priority, dueInDays ->
                onIntent(TasksIntent.AddTask(title, courseCode, priority, dueInDays))
            }
        )
    }
}
