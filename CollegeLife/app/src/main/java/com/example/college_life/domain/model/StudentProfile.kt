package com.example.college_life.domain.model

data class StudentProfile(
    val name: String,
    val studentId: String,
    val email: String,
    val major: String,
    val university: String,
    /** Study year, 1-based (Year 3). */
    val year: Int,
    /** Semester within the year (Semester 1 or 2). */
    val semester: Int
) {
    /** e.g. "Year 3 · Semester 1" */
    val yearLabel: String
        get() = "Year $year · Semester $semester"

    val firstName: String
        get() = name.trim().substringBefore(" ")

    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}
