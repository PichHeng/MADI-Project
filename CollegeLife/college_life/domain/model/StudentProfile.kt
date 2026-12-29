package com.example.college_life.domain.model

data class StudentProfile(
    val name: String,
    val studentId: String,
    val email: String,
    val major: String,
    val university: String,
    val yearLabel: String
) {
    val firstName: String
        get() = name.trim().substringBefore(" ")

    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}
