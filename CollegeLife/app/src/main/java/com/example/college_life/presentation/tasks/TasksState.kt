package com.example.college_life.presentation.tasks

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task

/**
 * In-memory task list for the UI layer.
 *
 * It survives rotation / process recreation through [Saver]. When a ViewModel + Room
 * are added later, this class is the one to replace (screens only see a List<Task>
 * and callbacks).
 */
class TasksState(initial: List<Task>) {

    val tasks = mutableStateListOf<Task>().apply { addAll(initial) }

    fun add(task: Task) {
        tasks.add(0, task)
    }

    fun toggle(id: String) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index >= 0) {
            tasks[index] = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
        }
    }

    fun remove(id: String) {
        tasks.removeAll { it.id == id }
    }

    companion object {
        val Saver: Saver<TasksState, Any> = listSaver<TasksState, List<Any>>(
            save = { state ->
                state.tasks.map { task ->
                    arrayListOf<Any>(
                        task.id,
                        task.title,
                        task.courseCode,
                        task.dueMillis,
                        task.priority.name,
                        task.isCompleted
                    )
                }
            },
            restore = { saved ->
                TasksState(
                    saved.map { row ->
                        Task(
                            id = row[0] as String,
                            title = row[1] as String,
                            courseCode = row[2] as String,
                            dueMillis = row[3] as Long,
                            priority = Priority.valueOf(row[4] as String),
                            isCompleted = row[5] as Boolean
                        )
                    }
                )
            }
        )
    }
}
