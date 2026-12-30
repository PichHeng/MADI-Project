package com.example.college_life.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class StudentProfileTest {

    private fun profile(name: String = "Dara Sok", year: Int = 3, semester: Int = 1) = StudentProfile(
        name = name,
        studentId = "ID",
        email = "a@b.c",
        major = "IT",
        university = "Uni",
        year = year,
        semester = semester
    )

    @Test
    fun `year label combines year and semester`() {
        assertEquals("Year 3 · Semester 1", profile().yearLabel)
        assertEquals("Year 1 · Semester 2", profile(year = 1, semester = 2).yearLabel)
    }

    @Test
    fun `first name and initials come from the full name`() {
        assertEquals("Dara", profile().firstName)
        assertEquals("DS", profile().initials)
        assertEquals("M", profile(name = "Madonna").initials)
    }
}
