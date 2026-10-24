package com.daygrid.app.domain

import java.time.LocalDate

data class HabitStats(
    val activeDays: Int,
    val totalValue: Double,
    val maxStreak: Int,
    val currentStreak: Int,
)

object HabitStatsCalculator {

    /**
     * Stats over the displayed window, LeetCode-style.
     * Current streak ends today; if today is unmarked it ends yesterday,
     * so the streak does not reset in the middle of the day.
     */
    fun compute(entries: Map<Long, Double>, window: List<DayCell>, today: LocalDate): HabitStats {
        fun marked(date: LocalDate): Boolean = (entries[date.toEpochDay()] ?: 0.0) > 0.0

        val pastDays = window.filter { !it.isFuture }

        val activeDays = pastDays.count { marked(it.date) }
        val totalValue = pastDays.sumOf { entries[it.date.toEpochDay()] ?: 0.0 }

        var maxStreak = 0
        var run = 0
        pastDays.forEach { day ->
            if (marked(day.date)) {
                run++
                maxStreak = maxOf(maxStreak, run)
            } else {
                run = 0
            }
        }

        val anchor = if (marked(today)) today else today.minusDays(1)
        var currentStreak = 0
        var cursor = anchor
        while (marked(cursor)) {
            currentStreak++
            cursor = cursor.minusDays(1)
        }

        return HabitStats(
            activeDays = activeDays,
            totalValue = totalValue,
            maxStreak = maxStreak,
            currentStreak = currentStreak,
        )
    }
}
