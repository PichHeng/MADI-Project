package com.example.college_life.domain.model

enum class StatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

enum class PriorityFilter(val label: String, val priority: Priority?) {
    ANY("Any priority", null),
    HIGH("High", Priority.HIGH),
    MEDIUM("Medium", Priority.MEDIUM),
    LOW("Low", Priority.LOW)
}

/** Sections of the Tasks list, in the order they are shown. */
enum class TaskGroup(val title: String) {
    OVERDUE("Overdue"),
    TODAY("Today"),
    THIS_WEEK("This week"),
    LATER("Later"),
    COMPLETED("Completed")
}

data class TaskSection(
    val group: TaskGroup,
    val tasks: List<Task>
)
