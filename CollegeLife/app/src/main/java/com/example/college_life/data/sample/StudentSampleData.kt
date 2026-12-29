package com.example.college_life.data.sample

import com.example.college_life.domain.model.StudentProfile

/** Placeholder student used until real user data exists. */
object StudentSampleData {
    val student = StudentProfile(
        name = "Dara Sok",
        studentId = "ITE-2024-0123",
        email = "dara.sok@student.edu",
        major = "Information Technology Engineering",
        university = "College of Information Technology",
        yearLabel = "Year 3 · Semester 1"
    )
}
