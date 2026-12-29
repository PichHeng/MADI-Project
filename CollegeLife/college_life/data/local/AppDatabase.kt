package com.example.college_life.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * The app's SQLite database.
 *
 * When you change a table, raise [version] and add a Migration. (While you are only
 * experimenting you can uninstall the app instead.)
 */
@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
