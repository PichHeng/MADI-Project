package com.example.college_life.domain.model

import com.example.college_life.util.TimeUtils

data class Course(
    val id: String,
    val code: String,
    val name: String,
    val instructor: String,
    val room: String,
    val day: WeekDay,
    /** Minutes since midnight, e.g. 07:00 = 420 */
    val startMinutes: Int,
    val endMinutes: Int,
    val credits: Int,
    val description: String
) {
    /** Human readable schedule, e.g. "Monday, 7:00 – 11:00 AM". */
    val schedule: String
        get() = "${day.label}, ${TimeUtils.formatRange(startMinutes, endMinutes)}"

    val timeRange: String
        get() = TimeUtils.formatRange(startMinutes, endMinutes)
}
