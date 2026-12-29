package com.example.college_life.domain.model

enum class Priority(val label: String, val rank: Int) {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2)
}

data class Task(
    val id: String,
    val title: String,
    /** Course code this assignment belongs to, or empty for a general task. */
    val courseCode: String,
    /** Deadline as epoch millis. */
    val dueMillis: Long,
    val priority: Priority,
    val isCompleted: Boolean = false
)
