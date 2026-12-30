package com.example.college_life.presentation.tasks

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.Task
import com.example.college_life.domain.model.TaskGroup
import com.example.college_life.domain.usecase.FilterTasksUseCase
import com.example.college_life.domain.usecase.GetUpcomingTasksUseCase
import com.example.college_life.domain.usecase.GetUrgentTasksUseCase
import com.example.college_life.domain.usecase.GroupTasksUseCase
import com.example.college_life.util.TimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The reducer is a pure function, so these tests need no coroutines, no Android and no
 * fake repository: give it a state and an intent, check the new state.
 */
class TasksReducerTest {

    private val reducer = TasksReducer(
        getUpcomingTasks = GetUpcomingTasksUseCase(),
        getUrgentTasks = GetUrgentTasksUseCase(),
        filterTasks = FilterTasksUseCase(),
        groupTasks = GroupTasksUseCase()
    )

    private fun task(
        id: String,
        title: String,
        dueInDays: Int,
        priority: Priority = Priority.MEDIUM,
        done: Boolean = false
    ) = Task(id, title, "ITE301", TimeUtils.dueMillisInDays(dueInDays), priority, done)

    private val tomorrow = task("a", "Lab report", 1, Priority.HIGH)
    private val nextWeek = task("b", "Essay", 5)
    private val finished = task("c", "Reading", -2, Priority.LOW, done = true)

    private fun loaded(): TasksUiState =
        reducer.reduce(TasksUiState(), TasksIntent.TasksLoaded(listOf(tomorrow, nextWeek, finished)))

    private fun TasksUiState.sectionIds() =
        sections.associate { it.group to it.tasks.map { t -> t.id } }

    @Test
    fun `initial state is loading and empty`() {
        val state = TasksUiState()

        assertTrue(state.isLoading)
        assertTrue(state.sections.isEmpty())
    }

    @Test
    fun `loaded tasks fill every derived field`() {
        val state = loaded()

        assertFalse(state.isLoading)
        assertEquals(3, state.tasks.size)
        assertEquals(listOf("a", "b"), state.upcoming.map { it.id })
        assertEquals(listOf("a"), state.urgent.map { it.id })
        assertEquals(2, state.pendingCount)
        assertEquals(1, state.completedCount)
        assertEquals(listOf("a"), state.sectionIds()[TaskGroup.THIS_WEEK]?.take(1))
        assertEquals(listOf("c"), state.sectionIds()[TaskGroup.COMPLETED])
    }

    @Test
    fun `search narrows the sections`() {
        val state = reducer.reduce(loaded(), TasksIntent.SearchChanged("essay"))

        assertEquals("essay", state.query)
        assertEquals(listOf("b"), state.sections.flatMap { it.tasks }.map { it.id })
        assertTrue(state.filtersActive)
    }

    @Test
    fun `search does not change counts or upcoming`() {
        val state = reducer.reduce(loaded(), TasksIntent.SearchChanged("essay"))

        assertEquals(2, state.pendingCount)
        assertEquals(1, state.completedCount)
        assertEquals(2, state.upcoming.size)
    }

    @Test
    fun `status filter completed shows only completed tasks`() {
        val state = reducer.reduce(loaded(), TasksIntent.StatusFilterChanged(StatusFilter.COMPLETED))

        assertEquals(listOf(TaskGroup.COMPLETED), state.sections.map { it.group })
    }

    @Test
    fun `priority filter keeps one priority`() {
        val state = reducer.reduce(loaded(), TasksIntent.PriorityFilterChanged(PriorityFilter.HIGH))

        assertEquals(listOf("a"), state.sections.flatMap { it.tasks }.map { it.id })
    }

    @Test
    fun `hiding completed in All removes the completed section only`() {
        val state = reducer.reduce(loaded(), TasksIntent.ShowCompletedInAllChanged(false))

        assertFalse(state.sections.any { it.group == TaskGroup.COMPLETED })
        assertEquals(1, state.completedCount)
    }

    @Test
    fun `clearing search and filters turns filtersActive off`() {
        var state = loaded()
        state = reducer.reduce(state, TasksIntent.SearchChanged("x"))
        state = reducer.reduce(state, TasksIntent.PriorityFilterChanged(PriorityFilter.LOW))
        assertTrue(state.filtersActive)

        state = reducer.reduce(state, TasksIntent.SearchChanged(""))
        state = reducer.reduce(state, TasksIntent.PriorityFilterChanged(PriorityFilter.ANY))

        assertFalse(state.filtersActive)
    }

    @Test
    fun `new data keeps the current search and filters`() {
        var state = reducer.reduce(loaded(), TasksIntent.SearchChanged("essay"))

        state = reducer.reduce(state, TasksIntent.TasksLoaded(listOf(nextWeek, task("d", "Essay draft 2", 6))))

        assertEquals("essay", state.query)
        assertEquals(listOf("b", "d"), state.sections.flatMap { it.tasks }.map { it.id })
    }

    @Test
    fun `add dialog opens, closes and closes after adding`() {
        var state = reducer.reduce(TasksUiState(), TasksIntent.OpenAddDialog)
        assertTrue(state.isAddDialogOpen)

        state = reducer.reduce(state, TasksIntent.DismissAddDialog)
        assertFalse(state.isAddDialogOpen)

        state = reducer.reduce(state, TasksIntent.OpenAddDialog)
        state = reducer.reduce(state, TasksIntent.AddTask("New", "", Priority.LOW, 1))
        assertFalse(state.isAddDialogOpen)
    }

    @Test
    fun `intents that only cause work leave the state unchanged`() {
        val before = loaded()

        listOf(
            TasksIntent.DeleteTask("a"),
            TasksIntent.UndoDelete,
            TasksIntent.ClearCompleted
        ).forEach { intent ->
            assertEquals(before, reducer.reduce(before, intent))
        }
    }

    // ---------------- "Are you sure?" before ticking / unticking ----------------

    @Test
    fun `tapping a checkbox only asks, it does not change the task`() {
        val state = reducer.reduce(loaded(), TasksIntent.RequestToggle("a"))

        assertEquals("a", state.pendingToggleId)
        assertEquals("a", state.pendingToggleTask?.id)
        assertEquals(loaded().tasks, state.tasks)
        assertFalse(state.tasks.first { it.id == "a" }.isCompleted)
    }

    @Test
    fun `asking works for a completed task too (unticking)`() {
        val state = reducer.reduce(loaded(), TasksIntent.RequestToggle("c"))

        assertTrue(state.pendingToggleTask?.isCompleted == true)
    }

    @Test
    fun `cancelling closes the question`() {
        var state = reducer.reduce(loaded(), TasksIntent.RequestToggle("a"))

        state = reducer.reduce(state, TasksIntent.DismissToggleConfirm)

        assertEquals(null, state.pendingToggleId)
        assertEquals(null, state.pendingToggleTask)
    }

    @Test
    fun `confirming closes the question`() {
        var state = reducer.reduce(loaded(), TasksIntent.RequestToggle("a"))

        state = reducer.reduce(state, TasksIntent.ToggleTask("a"))

        assertEquals(null, state.pendingToggleId)
    }

    @Test
    fun `a question about a task that disappears is dropped`() {
        var state = reducer.reduce(loaded(), TasksIntent.RequestToggle("a"))

        state = reducer.reduce(state, TasksIntent.TasksLoaded(listOf(nextWeek, finished)))

        assertEquals(null, state.pendingToggleId)
    }

    @Test
    fun `a question stays open when other data refreshes`() {
        var state = reducer.reduce(loaded(), TasksIntent.RequestToggle("a"))

        state = reducer.reduce(state, TasksIntent.TasksLoaded(listOf(tomorrow, nextWeek)))

        assertEquals("a", state.pendingToggleId)
    }

    @Test
    fun `same state and intent always give the same result`() {
        val intent = TasksIntent.SearchChanged("lab")

        assertEquals(reducer.reduce(loaded(), intent), reducer.reduce(loaded(), intent))
    }
}
