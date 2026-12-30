package com.example.college_life.domain.model

/** ថ្ងៃមួយដែលអាចជ្រើសរើសក្នុង deadline picker */
data class DeadlineDay(
    /** 0 = ថ្ងៃនេះ, 1 = ស្អែក ... (ត្រូវនឹង `dueInDays` ដែល AddTask ប្រើស្រាប់) */
    val daysFromToday: Int,
    val weekDay: WeekDay,
    val dayOfMonth: Int,
    /** អក្សរលើ chip ឧ. "Mon 5 Jan" */
    val label: String
)

/** សប្តាហ៍មួយ ច័ន្ទ→អាទិត្យ (សប្តាហ៍ទី 0 ចាប់ផ្តើមពីថ្ងៃនេះ) */
data class DeadlineWeek(
    val title: String,
    /** ឧ. "5 Jan – 11 Jan" */
    val rangeLabel: String,
    val days: List<DeadlineDay>
)