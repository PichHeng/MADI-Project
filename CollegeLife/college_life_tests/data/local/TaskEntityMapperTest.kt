package com.example.college_life.data.local

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskEntityMapperTest {

    private val task = Task(
        id = "t1",
        title = "Lab 04",
        courseCode = "ITE307",
        dueMillis = 1_800_000_000_000L,
        priority = Priority.HIGH,
        isCompleted = true
    )

    @Test
    fun `task survives a round trip through the entity`() {
        assertEquals(task, task.toEntity().toDomain())
    }

    @Test
    fun `every priority survives a round trip`() {
        Priority.values().forEach { priority ->
            val original = task.copy(priority = priority)
            assertEquals(original, original.toEntity().toDomain())
        }
    }

    @Test
    fun `priority is stored by name`() {
        assertEquals("HIGH", task.toEntity().priority)
    }

    @Test
    fun `unknown stored priority falls back to medium instead of crashing`() {
        val entity = task.toEntity().copy(priority = "URGENT_FROM_THE_FUTURE")

        assertEquals(Priority.MEDIUM, entity.toDomain().priority)
    }
}
