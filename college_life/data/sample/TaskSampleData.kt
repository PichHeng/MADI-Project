package com.example.college_life.data.sample

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import com.example.college_life.util.TimeUtils

/**
 * Sample tasks. Deadlines are relative to "today" so the demo always looks current.
 * (Function, not a val, so the dates are computed when the app starts.)
 */
object TaskSampleData {

    fun tasks(): List<Task> = listOf(
        Task(
            id = "task_001",
            title = "Lab 04 – Compose layouts",
            courseCode = "ITE307",
            dueMillis = TimeUtils.dueMillisInDays(1),
            priority = Priority.HIGH
        ),
        Task(
            id = "task_002",
            title = "Cloud deployment lab report",
            courseCode = "ITE306",
            dueMillis = TimeUtils.dueMillisInDays(-1),
            priority = Priority.HIGH
        ),
        Task(
            id = "task_003",
            title = "Figma prototype – Home screen",
            courseCode = "ITE303",
            dueMillis = TimeUtils.dueMillisInDays(3),
            priority = Priority.MEDIUM
        ),
        Task(
            id = "task_004",
            title = "Linux commands worksheet",
            courseCode = "ITE302",
            dueMillis = TimeUtils.dueMillisInDays(4),
            priority = Priority.MEDIUM
        ),
        Task(
            id = "task_005",
            title = "Subnetting practice set",
            courseCode = "ITE304",
            dueMillis = TimeUtils.dueMillisInDays(6),
            priority = Priority.MEDIUM
        ),
        Task(
            id = "task_006",
            title = "English essay – first draft",
            courseCode = "ITE305",
            dueMillis = TimeUtils.dueMillisInDays(7),
            priority = Priority.LOW
        ),
        Task(
            id = "task_007",
            title = "ML mini-project proposal",
            courseCode = "ITE301",
            dueMillis = TimeUtils.dueMillisInDays(10),
            priority = Priority.LOW
        ),
        Task(
            id = "task_008",
            title = "Read OS chapter 5",
            courseCode = "ITE302",
            dueMillis = TimeUtils.dueMillisInDays(-2),
            priority = Priority.LOW,
            isCompleted = true
        ),
        Task(
            id = "task_009",
            title = "Python notebook exercises",
            courseCode = "ITE301",
            dueMillis = TimeUtils.dueMillisInDays(-4),
            priority = Priority.MEDIUM,
            isCompleted = true
        ),
    )
}
