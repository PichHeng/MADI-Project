package com.example.college_life

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.college_life.di.AppContainer
import com.example.college_life.presentation.navigation.MainScreen
import com.example.college_life.presentation.settings.ThemeMode
import com.example.college_life.presentation.settings.UserSettings
import com.example.college_life.ui.theme.College_lifeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Creates the database + repository (does nothing if already created).
        AppContainer.init(applicationContext)

        setContent {

            // Settings live above the theme so toggling dark mode re-themes the whole app.
            var settings by rememberSaveable(stateSaver = UserSettings.Saver) {
                mutableStateOf(UserSettings())
            }

            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            College_lifeTheme(darkTheme = darkTheme) {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        settings = settings,
                        onSettingsChange = { settings = it }
                    )
                }
            }
        }
    }
}
