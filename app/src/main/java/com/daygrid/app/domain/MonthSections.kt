package com.daygrid.app.domain

import java.time.LocalDate
import java.time.YearMonth

/**
 * A calendar month block: every window cell whose date falls in this month.
 * A week-column split by the month boundary belongs to both adjacent sections;
 * the cells of the other month are simply not drawn (staggered edge).
 */
data class MonthSection(
    val month: YearMonth,
    val weeks: List<Int>, // global week-column indices overlapping the month
)

const val DEFAULT_GAP_UNITS = 1.5f
const val DAYS_PER_WEEK = 7

fun monthSections(allDates: List<LocalDate>): List<MonthSection> {
    if (allDates.isEmpty()) return emptyList()
    val weeksByMonth = LinkedHashMap<YearMonth, MutableList<Int>>()
    allDates.forEachIndexed { index, date ->
        val month = YearMonth.from(date)
        val week = index / DAYS_PER_WEEK // column-major order: 7 cells per week-column
        weeksByMonth.getOrPut(month) { mutableListOf() }.apply {
            if (isEmpty() || last() != week) add(week)
        }
    }
    return weeksByMonth.map { (month, weeks) -> MonthSection(month, weeks) }
}

fun sectionWidthUnits(section: MonthSection): Float = section.weeks.size.toFloat()

fun sectionStartUnits(sections: List<MonthSection>, index: Int, gapUnits: Float = DEFAULT_GAP_UNITS): Float {
    var units = 0f
    for (i in 0 until index) units += sectionWidthUnits(sections[i]) + gapUnits
    return units
}

fun totalWidthUnits(sections: List<MonthSection>, gapUnits: Float = DEFAULT_GAP_UNITS): Float {
    if (sections.isEmpty()) return 0f
    val cells = sections.sumOf { sectionWidthUnits(it).toDouble() }
    return cells.toFloat() + (sections.size - 1) * gapUnits
}

/** Index of a global week-column inside this section, or -1 if it does not overlap. */
fun MonthSection.localColumn(globalCol: Int): Int = weeks.indexOf(globalCol)

/** x of a cell in units, placed by its own date's month; null if outside the window layout. */
fun cellXUnits(
    sections: List<MonthSection>,
    globalCol: Int,
    date: LocalDate,
    gapUnits: Float = DEFAULT_GAP_UNITS,
): Float? {
    val index = sections.indexOfFirst { it.month == YearMonth.from(date) }
    if (index < 0) return null
    val local = sections[index].localColumn(globalCol)
    if (local < 0) return null
    return sectionStartUnits(sections, index, gapUnits) + local
}

/**
 * The date whose cell is drawn at the given unit coordinates, or null when the tap
 * landed on a section gap or on a phantom slot of a week split between two months
 * (that date is drawn in the adjacent section, so this spot is visually empty).
 * Inverse of [cellXUnits] — the single geometry source shared by drawing and taps.
 */
fun dateAtUnit(
    sections: List<MonthSection>,
    dates: List<LocalDate>,
    xUnits: Float,
    row: Int,
    gapUnits: Float = DEFAULT_GAP_UNITS,
): LocalDate? {
    if (row !in 0 until DAYS_PER_WEEK) return null
    dates.forEachIndexed { index, date ->
        if (index % DAYS_PER_WEEK != row) return@forEachIndexed
        val x = cellXUnits(sections, index / DAYS_PER_WEEK, date, gapUnits) ?: return@forEachIndexed
        // The cell occupies the unit slot [x, x + 1); sections start at fractional
        // units because of the gap, so a floor comparison would pick the wrong date.
        if (xUnits >= x && xUnits < x + 1f) return date
    }
    return null
}
