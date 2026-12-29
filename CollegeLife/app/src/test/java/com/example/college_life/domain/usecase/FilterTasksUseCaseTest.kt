package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Priority
import com.example.college_life.domain.model.PriorityFilter
import com.example.college_life.domain.model.StatusFilter
import com.example.college_life.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterTasksUseCaseTest {

    private val filter = FilterTasksUseCase()

    private val lab = Task("1", "Lab 04 – Compose layouts", "ITE307", 0L, Priority.HIGH)
    private val report = Task("2", "Cloud deployment report", "ITE306", 0L, Priority.MEDIUM)
    private val essay = Task("3", "English essay", "ITE305", 0L, Priority.LOW, isCompleted = true)
    private val all = listOf(lab, report, essay)

    private fun run(
        query: String = "",
        status: StatusFilter = StatusFilter.ALL,
        priority: PriorityFilter = PriorityFilter.ANY,
        showCompletedInAll: Boolean = true
    ) = filter(all, query, status, priority, showCompletedInAll).map { it.id }

    @Test
    fun `no filters returns everything in the same order`() {
        assertEquals(listOf("1", "2", "3"), run())
    }

    @Test
    fun `query matches the title ignoring case`() {
        assertEquals(listOf("1"), run(query = "COMPOSE"))
    }

    @Test
    fun `query matches the course code`() {
        assertEquals(listOf("2"), run(query = "ite306"))
    }

    @Test
    fun `query is trimmed and blank query means no filter`() {
        assertEquals(listOf("3"), run(query = "  essay  "))
        assertEquals(listOf("1", "2", "3"), run(query = "   "))
    }

    @Test
    fun `query with no match returns nothing`() {
        assertEquals(emptyList<String>(), run(query = "zzz"))
    }

    @Test
    fun `priority filter keeps only that priority`() {
        assertEquals(listOf("1"), run(priority = PriorityFilter.HIGH))
        assertEquals(listOf("3"), run(priority = PriorityFilter.LOW))
    }

    @Test
    fun `status filter pending and completed`() {
        assertEquals(listOf("1", "2"), run(status = StatusFilter.PENDING))
        assertEquals(listOf("3"), run(status = StatusFilter.COMPLETED))
    }

    @Test
    fun `all hides completed tasks when the setting is off`() {
        assertEquals(listOf("1", "2"), run(showCompletedInAll = false))
    }

    @Test
    fun `completed filter still shows completed tasks when the setting is off`() {
        assertEquals(listOf("3"), run(status = StatusFilter.COMPLETED, showCompletedInAll = false))
    }

    @Test
    fun `filters combine`() {
        assertEquals(listOf("2"), run(query = "ite", status = StatusFilter.PENDING, priority = PriorityFilter.MEDIUM))
        assertEquals(emptyList<String>(), run(query = "essay", status = StatusFilter.PENDING))
    }
}
