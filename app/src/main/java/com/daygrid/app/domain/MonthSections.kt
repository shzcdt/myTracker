package com.daygrid.app.domain

import java.time.LocalDate
import java.time.YearMonth

/** A run of consecutive week-columns whose week start falls in the same month. */
data class MonthSection(val firstCol: Int, val lastCol: Int, val month: YearMonth)

const val DEFAULT_GAP_UNITS = 1.5f

/**
 * Groups columns into month sections: a column belongs to the month of its
 * week start (column 0 is partial, but its start is a true week start).
 */
fun monthSections(columnStartDates: List<LocalDate>): List<MonthSection> {
    if (columnStartDates.isEmpty()) return emptyList()
    val sections = mutableListOf<MonthSection>()
    var current = MonthSection(0, 0, YearMonth.from(columnStartDates[0]))
    for (col in 1 until columnStartDates.size) {
        val month = YearMonth.from(columnStartDates[col])
        if (month == current.month) {
            current = current.copy(lastCol = col)
        } else {
            sections += current
            current = MonthSection(col, col, month)
        }
    }
    sections += current
    return sections
}

/** x position of a column in cell units: column index plus all gaps to its left. */
fun columnX(col: Int, sections: List<MonthSection>, gapUnits: Float = DEFAULT_GAP_UNITS): Float =
    col + sections.count { it.lastCol < col } * gapUnits

/** Total grid width in cell units: all columns plus gaps between sections. */
fun totalWidthUnits(sections: List<MonthSection>, gapUnits: Float = DEFAULT_GAP_UNITS): Float {
    if (sections.isEmpty()) return 0f
    val columns = sections.last().lastCol + 1
    return columns + (sections.size - 1) * gapUnits
}
