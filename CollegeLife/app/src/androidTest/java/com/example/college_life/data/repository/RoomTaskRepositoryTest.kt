package com.example.college_life.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.college_life.data.local.AppDatabase
import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * INSTRUMENTED test (runs on an emulator/device): it uses a real Room database kept in
 * memory, so it checks the SQL in TaskDao and the mapping in RoomTaskRepository.
 */
@RunWith(AndroidJUnit4::class)
class RoomTaskRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: RoomTaskRepository

    private fun task(id: String, due: Long = 0L, title: String = "Task $id") = Task(
        id = id,
        title = title,
        courseCode = "ITE301",
        dueMillis = due,
        priority = Priority.MEDIUM,
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repo = RoomTaskRepository(db.taskDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun addedTaskCanBeReadBack() = runBlocking {
        repo.addTask(task("a"))

        assertEquals("a", repo.getTask("a")?.id)
        assertEquals(listOf("a"), repo.observeTasks().first().map(Task::id))
    }

    @Test
    fun updateReplacesTheExistingRow() = runBlocking {
        repo.addTask(task("a", title = "Old"))

        repo.updateTask(task("a", title = "New"))

        assertEquals("New", repo.getTask("a")?.title)
        assertEquals(1, repo.observeTasks().first().size)
    }

    @Test
    fun deleteRemovesTheRow() = runBlocking {
        repo.addTask(task("a"))
        repo.addTask(task("b"))

        repo.deleteTask("a")

        assertNull(repo.getTask("a"))
        assertEquals(listOf("b"), repo.observeTasks().first().map(Task::id))
    }

    @Test
    fun tasksAreEmittedNearestDeadlineFirst() = runBlocking {
        repo.addTask(task("late", due = 300))
        repo.addTask(task("soon", due = 100))
        repo.addTask(task("mid", due = 200))

        assertEquals(listOf("soon", "mid", "late"), repo.observeTasks().first().map(Task::id))
    }
}
