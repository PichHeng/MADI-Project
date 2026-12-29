package com.example.college_life.data.sample

import com.example.college_life.domain.model.Course
import com.example.college_life.domain.model.WeekDay

object CourseSampleData {

    // Times are minutes since midnight: 07:00 = 7 * 60
    private const val H7 = 7 * 60
    private const val H10 = 10 * 60
    private const val H11 = 11 * 60
    private const val H13 = 13 * 60
    private const val H17 = 17 * 60

    val courses = listOf(
        Course(
            id = "course_001",
            code = "ITE301",
            name = "Machine Learning",
            instructor = "Bo Nyka",
            room = "ROOM T405",
            day = WeekDay.MONDAY,
            startMinutes = H7,
            endMinutes = H11,
            credits = 3,
            description = "Learn About Ai and Machine Learning with Python!"
        ),
        Course(
            id = "course_002",
            code = "ITE302",
            name = "Operating System",
            instructor = "Kor Sokchea",
            room = "Online Class",
            day = WeekDay.TUESDAY,
            startMinutes = H7,
            endMinutes = H10,
            credits = 3,
            description = "Study about Operating System like Windows, Linux and MacOS."
        ),
        Course(
            id = "course_003",
            code = "ITE303",
            name = "UI/UX Design and Development",
            instructor = "Toem Theara",
            room = "Online Class",
            day = WeekDay.WEDNESDAY,
            startMinutes = H7,
            endMinutes = H11,
            credits = 3,
            description = "Learning about Ui and Ux and design with Figma."
        ),
        Course(
            id = "course_004",
            code = "ITE304",
            name = "Network Engineering",
            instructor = "Houn Seak",
            room = "ROOM T405",
            day = WeekDay.THURSDAY,
            startMinutes = H7,
            endMinutes = H11,
            credits = 3,
            description = "Study and learn about networking."
        ),
        Course(
            id = "course_005",
            code = "ITE305",
            name = "English",
            instructor = "Kim Sovannarith",
            room = "Online Class",
            day = WeekDay.FRIDAY,
            startMinutes = H7,
            endMinutes = H10,
            credits = 3,
            description = "Master English course."
        ),
        Course(
            id = "course_006",
            code = "ITE306",
            name = "Web Technology and Cloud Computing",
            instructor = "Sao Kimsong",
            room = "ROOM T405",
            day = WeekDay.SATURDAY,
            startMinutes = H7,
            endMinutes = H11,
            credits = 3,
            description = "Mastering web technology and study about cloud computing."
        ),
        Course(
            id = "course_007",
            code = "ITE307",
            name = "Mobile Application",
            instructor = "Hang Sopheak",
            room = "ROOM T405",
            day = WeekDay.SATURDAY,
            startMinutes = H13,
            endMinutes = H17,
            credits = 5,
            description = "Study about Mobile Application with Kotlin programming."
        ),
    )
}
