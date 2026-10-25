package com.daygrid.app.domain

import com.daygrid.app.data.model.Habit
import java.time.DayOfWeek
import java.time.LocalDate

/** One cell of the year grid, column-major (weeks are columns). */
data class DayCell(val date: LocalDate, val level: CellLevel, val isFuture: Boolean) {
    fun isToday(today: LocalDate): Boolean = date == today
}

object GridCalculator {

    /** First day of the rolling window so that [today] lands in the last column. */
    fun windowStart(today: LocalDate, columns: Int, firstDayOfWeek: DayOfWeek): LocalDate {
        val offsetInColumn = ((today.dayOfWeek.value - firstDayOfWeek.value) + 7) % 7
        return today.minusDays((columns - 1) * 7L + offsetInColumn)
    }

    fun cells(today: LocalDate, columns: Int, firstDayOfWeek: DayOfWeek): List<LocalDate> {
        val start = windowStart(today, columns, firstDayOfWeek)
        return List(columns * 7) { start.plusDays(it.toLong()) }
    }

    /**
     * Column count that fills the widget area: cell size is height/7 so all rows
     * are visible, then as many weekly columns as the width fits once month
     * section gaps are accounted for (12..53).
     */
    fun fitColumns(
        today: LocalDate,
        widthPx: Int,
        heightPx: Int,
        firstDayOfWeek: DayOfWeek,
        minColumns: Int = 12,
        maxColumns: Int = 53,
        gapUnits: Float = DEFAULT_GAP_UNITS,
    ): Int {
        val cellFromHeight = heightPx / 7f
        if (cellFromHeight <= 0f) return maxColumns
        var columns = maxColumns
        while (columns > minColumns) {
            val start = windowStart(today, columns, firstDayOfWeek)
            val allDates = List(columns * 7) { start.plusDays(it.toLong()) }
            val widthUnits = totalWidthUnits(monthSections(allDates), gapUnits)
            if (widthUnits * cellFromHeight <= widthPx) return columns
            columns--
        }
        return minColumns
    }
}

fun buildDayCells(
    habit: Habit,
    entries: Map<Long, Double>,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek,
    columns: Int,
): List<DayCell> = GridCalculator.cells(today, columns, firstDayOfWeek).map { date ->
    DayCell(
        date = date,
        level = levelFor(habit.type, entries[date.toEpochDay()], habit.dailyGoal),
        isFuture = date > today,
    )
}

fun firstDayOfWeek(): DayOfWeek =
    java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).firstDayOfWeek
