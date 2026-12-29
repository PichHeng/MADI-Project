package com.example.college_life.di

import android.content.Context
import androidx.room.Room
import com.example.college_life.data.local.AppDatabase
import com.example.college_life.data.local.toEntity
import com.example.college_life.data.repository.RoomTaskRepository
import com.example.college_life.data.sample.TaskSampleData
import com.example.college_life.domain.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Manual dependency injection: the one place that decides WHICH implementation is used.
 *
 * Call [init] once from MainActivity.onCreate (safe to call again). Hilt/Koin can
 * replace this later without touching other layers.
 */
object AppContainer {

    /** Put sample tasks in an empty database so the demo is not blank. Turn off for real data. */
    private const val SEED_SAMPLE_DATA = true

    private const val KEY_SEEDED = "sample_tasks_seeded"

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var repository: TaskRepository? = null

    val taskRepository: TaskRepository
        get() = checkNotNull(repository) {
            "AppContainer.init(context) must be called before using the repository"
        }

    @Synchronized
    fun init(context: Context) {
        if (repository != null) return

        val database = Room
            .databaseBuilder(context.applicationContext, AppDatabase::class.java, "clife.db")
            .build()
        val dao = database.taskDao()

        // Seed only once per install. (Checking "table is empty" instead would bring the
        // samples back after the user deletes every task.)
        val prefs = context.applicationContext.getSharedPreferences("clife_prefs", Context.MODE_PRIVATE)
        if (SEED_SAMPLE_DATA && !prefs.getBoolean(KEY_SEEDED, false)) {
            appScope.launch {
                dao.upsertAll(TaskSampleData.tasks().map { it.toEntity() })
                prefs.edit().putBoolean(KEY_SEEDED, true).apply()
            }
        }

        repository = RoomTaskRepository(dao)
    }
}
