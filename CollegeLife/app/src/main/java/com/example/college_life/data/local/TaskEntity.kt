package com.example.college_life.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task

/**
 * How a Task is stored in the database.
 *
 * This is a DATA-layer class. The domain `Task` stays free of Room annotations, so the
 * database can change without touching business rules. Priority is stored as its name
 * ("HIGH") so no TypeConverter is needed.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val courseCode: String,
    val dueMillis: Long,
    val priority: String,
    val isCompleted: Boolean
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    courseCode = courseCode,
    dueMillis = dueMillis,
    // A bad value (for example from a future app version) must not crash the app.
    priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.MEDIUM),
    isCompleted = isCompleted
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    courseCode = courseCode,
    dueMillis = dueMillis,
    priority = priority.name,
    isCompleted = isCompleted
)
