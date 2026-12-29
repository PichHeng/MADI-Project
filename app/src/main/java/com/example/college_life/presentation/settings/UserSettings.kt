package com.example.college_life.presentation.settings

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** User preferences held at the top of the app so the theme can react to them. */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val classReminders: Boolean = true,
    val deadlineAlerts: Boolean = true,
    val showCompletedTasks: Boolean = true
) {
    companion object {
        val Saver: Saver<UserSettings, Any> = listSaver<UserSettings, Any>(
            save = {
                listOf(
                    it.themeMode.name,
                    it.classReminders,
                    it.deadlineAlerts,
                    it.showCompletedTasks
                )
            },
            restore = {
                UserSettings(
                    themeMode = ThemeMode.valueOf(it[0] as String),
                    classReminders = it[1] as Boolean,
                    deadlineAlerts = it[2] as Boolean,
                    showCompletedTasks = it[3] as Boolean
                )
            }
        )
    }
}
