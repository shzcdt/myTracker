package com.daygrid.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class HabitStatsTest {

    // 2026-10-14 is a Wednesday
    private val today: LocalDate = LocalDate.of(2026, 10, 14)

    // Two-week window Mon Oct 5 .. Sun Oct 18 (today index 9, future = Oct 15..18)
    private fun window(): List<DayCell> =
        GridCalculator.cells(today, 2, DayOfWeek.MONDAY).map { DayCell(it, CellLevel.EMPTY, it > today) }

    private fun entriesOf(vararg days: LocalDate): Map<Long, Double> =
        days.associate { it.toEpochDay() to 1.0 }

    @Test
    fun emptyDataGivesZeros() {
        val stats = HabitStatsCalculator.compute(emptyMap(), window(), today)
        assertEquals(0, stats.activeDays)
        assertEquals(0, stats.maxStreak)
        assertEquals(0, stats.currentStreak)
        assertEquals(0.0, stats.totalValue, 0.0)
    }

    @Test
    fun countsActiveDaysAndTotal() {
        val stats = HabitStatsCalculator.compute(
            entriesOf(today, today.minusDays(1), today.minusDays(4)),
            window(),
            today,
        )
        assertEquals(3, stats.activeDays)
        assertEquals(3.0, stats.totalValue, 0.0)
    }

    @Test
    fun currentStreakCountsMarkedToday() {
        val stats = HabitStatsCalculator.compute(
            entriesOf(today, today.minusDays(1), today.minusDays(2)),
            window(),
            today,
        )
        assertEquals(3, stats.currentStreak)
    }

    @Test
    fun currentStreakFallsBackToYesterdayWhenTodayUnmarked() {
        val stats = HabitStatsCalculator.compute(
            entriesOf(today.minusDays(1), today.minusDays(2), today.minusDays(3)),
            window(),
            today,
        )
        assertEquals(3, stats.currentStreak)
    }

    @Test
    fun streakResetsOnGapButMaxRemembers() {
        val stats = HabitStatsCalculator.compute(
            entriesOf(today.minusDays(9), today.minusDays(8), today.minusDays(5), today.minusDays(4)),
            window(),
            today,
        )
        assertEquals(2, stats.maxStreak)
        assertEquals(0, stats.currentStreak)
    }
}
