package com.example.college_life.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.college_life.domain.model.StudentProfile
import com.example.college_life.presentation.settings.ThemeMode
import com.example.college_life.presentation.settings.UserSettings
import com.example.college_life.ui.components.CLifeCard
import com.example.college_life.ui.components.CLifeInfoRow
import com.example.college_life.ui.components.CLifeScreenHeader
import com.example.college_life.ui.components.CLifeSectionHeader
import com.example.college_life.ui.components.CLifeSwitchRow

/**
 * Profile / Settings: student information, dark mode and preferences.
 */
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    settings: UserSettings,
    onSettingsChange: (UserSettings) -> Unit,
    courseCount: Int,
    totalCredits: Int,
    pendingTasks: Int,
    modifier: Modifier = Modifier
) {
    val systemDark = isSystemInDarkTheme()
    val followsSystem = settings.themeMode == ThemeMode.SYSTEM
    val darkActive = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {
            CLifeScreenHeader(
                title = "Profile",
                subtitle = "Your student information and preferences"
            )
        }

        // ---- Student summary ----
        item {
            StudentSummaryCard(
                profile = profile,
                courseCount = courseCount,
                totalCredits = totalCredits,
                pendingTasks = pendingTasks
            )
        }

        // ---- Student information ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CLifeSectionHeader(title = "Student information")
                CLifeCard(modifier = Modifier.fillMaxWidth()) {
                    CLifeInfoRow(Icons.Filled.Badge, "Student ID", profile.studentId)
                    RowDivider()
                    CLifeInfoRow(Icons.Filled.School, "Major", profile.major)
                    RowDivider()
                    CLifeInfoRow(Icons.Filled.DateRange, "Year / Semester", profile.yearLabel)
                    RowDivider()
                    CLifeInfoRow(Icons.Filled.Class, "University", profile.university)
                    RowDivider()
                    CLifeInfoRow(Icons.Filled.Email, "Email", profile.email)
                }
            }
        }

        // ---- Appearance ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CLifeSectionHeader(title = "Appearance")
                CLifeCard(modifier = Modifier.fillMaxWidth()) {
                    CLifeSwitchRow(
                        icon = Icons.Filled.Settings,
                        title = "Use system theme",
                        subtitle = "Match your phone's light or dark setting",
                        checked = followsSystem,
                        onCheckedChange = { follow ->
                            val mode = when {
                                follow -> ThemeMode.SYSTEM
                                systemDark -> ThemeMode.DARK
                                else -> ThemeMode.LIGHT
                            }
                            onSettingsChange(settings.copy(themeMode = mode))
                        }
                    )
                    RowDivider()
                    CLifeSwitchRow(
                        icon = Icons.Filled.DarkMode,
                        title = "Dark mode",
                        subtitle = if (followsSystem) {
                            "Turn off “Use system theme” to choose"
                        } else {
                            "Easier on the eyes in low light"
                        },
                        checked = darkActive,
                        enabled = !followsSystem,
                        onCheckedChange = { dark ->
                            onSettingsChange(
                                settings.copy(
                                    themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT
                                )
                            )
                        }
                    )
                }
            }
        }

        // ---- Preferences ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CLifeSectionHeader(title = "Preferences")
                CLifeCard(modifier = Modifier.fillMaxWidth()) {
                    CLifeSwitchRow(
                        icon = Icons.Filled.Notifications,
                        title = "Class reminders",
                        subtitle = "Get a heads-up before a class starts",
                        checked = settings.classReminders,
                        onCheckedChange = {
                            onSettingsChange(settings.copy(classReminders = it))
                        }
                    )
                    RowDivider()
                    CLifeSwitchRow(
                        icon = Icons.Filled.Assignment,
                        title = "Deadline alerts",
                        subtitle = "Remind me before assignments are due",
                        checked = settings.deadlineAlerts,
                        onCheckedChange = {
                            onSettingsChange(settings.copy(deadlineAlerts = it))
                        }
                    )
                    RowDivider()
                    CLifeSwitchRow(
                        icon = Icons.Filled.CheckCircle,
                        title = "Show completed tasks",
                        subtitle = "Include finished tasks in the All filter",
                        checked = settings.showCompletedTasks,
                        onCheckedChange = {
                            onSettingsChange(settings.copy(showCompletedTasks = it))
                        }
                    )
                }
            }
        }

        item {
            Text(
                text = "C-Life · Collect Life",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun StudentSummaryCard(
    profile: StudentProfile,
    courseCount: Int,
    totalCredits: Int,
    pendingTasks: Int
) {
    CLifeCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.initials,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = profile.studentId,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Stat(value = courseCount.toString(), label = "Courses", modifier = Modifier.weight(1f))
                Stat(value = totalCredits.toString(), label = "Credits", modifier = Modifier.weight(1f))
                Stat(value = pendingTasks.toString(), label = "Pending", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Stat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
