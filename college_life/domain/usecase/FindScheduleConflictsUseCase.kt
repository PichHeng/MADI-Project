package com.example.college_life.domain.usecase

import com.example.college_life.domain.model.Course

/**
 * Finds pairs of classes on the same day whose times overlap.
 *
 * Algorithm: group by day → sort by start time → for each class, compare it with the
 * following classes only while they start before it ends. Classes that merely touch
 * (one ends exactly when the next starts) are NOT a conflict.
 *
 * Complexity: O(n log n) for sorting, plus the number of conflicts found.
 */
class FindScheduleConflictsUseCase {
    operator fun invoke(courses: List<Course>): List<Pair<Course, Course>> {
        val conflicts = mutableListOf<Pair<Course, Course>>()

        courses.groupBy { it.day }.values.forEach { sameDay ->
            val sorted = sameDay.sortedBy { it.startMinutes }

            for (i in sorted.indices) {
                var j = i + 1
                // Sorted by start, so once one does not overlap, none after it will.
                while (j < sorted.size && sorted[j].startMinutes < sorted[i].endMinutes) {
                    conflicts += sorted[i] to sorted[j]
                    j++
                }
            }
        }
        return conflicts
    }
}
