package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.DeadlineDay
import com.example.college_life.domain.model.DeadlineWeek
import com.example.college_life.util.TimeUtils

class GetDeadlineWeeksUseCase {

    operator fun invoke(
        weekCount: Int = 8,
        nowMillis: Long = System.currentTimeMillis()
    ): List<DeadlineWeek> {
        val todayIndex = TimeUtils.weekDayOf(nowMillis).ordinal   // ច័ន្ទ = 0 ... អាទិត្យ = 6
        val daysLeftThisWeek = 7 - todayIndex                      // ពីថ្ងៃនេះ ដល់អាទិត្យ

        return (0 until weekCount).map { week ->
            val firstOffset = if (week == 0) 0 else daysLeftThisWeek + (week - 1) * 7
            val length = if (week == 0) daysLeftThisWeek else 7

            val days = (0 until length).map { i ->
                val offset = firstOffset + i
                val millis = TimeUtils.addDays(nowMillis, offset)
                DeadlineDay(
                    daysFromToday = offset,
                    weekDay = TimeUtils.weekDayOf(millis),
                    dayOfMonth = TimeUtils.dayOfMonth(millis),
                    label = TimeUtils.formatDayChip(millis)
                )
            }

            DeadlineWeek(
                title = when (week) {
                    0 -> "This week"
                    1 -> "Next week"
                    else -> "In $week weeks"
                },
                rangeLabel = "${TimeUtils.formatShortDate(TimeUtils.addDays(nowMillis, firstOffset))} – " +
                        TimeUtils.formatShortDate(TimeUtils.addDays(nowMillis, firstOffset + length - 1)),
                days = days
            )
        }
    }
}