package com.daygrid.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthSectionsTest {

    @Test
    fun singleMonthWindowGivesOneSection() {
        val dates = List(21) { LocalDate.of(2026, 10, 5).plusDays(it.toLong()) } // Oct 5..25, 3 weeks
        val sections = monthSections(dates)
        assertEquals(1, sections.size)
        assertEquals(YearMonth.of(2026, 10), sections[0].month)
        assertEquals(listOf(0, 1, 2), sections[0].weeks)
    }

    @Test
    fun boundaryWeekBelongsToBothSections() {
        // Mon Oct 26 .. Sun Nov 8: the first week is split between the months
        val dates = List(14) { LocalDate.of(2026, 10, 26).plusDays(it.toLong()) }
        val sections = monthSections(dates)
        assertEquals(2, sections.size)
        assertEquals(YearMonth.of(2026, 10), sections[0].month)
        assertEquals(listOf(0), sections[0].weeks)
        assertEquals(YearMonth.of(2026, 11), sections[1].month)
        assertEquals(listOf(0, 1), sections[1].weeks)
    }

    @Test
    fun emptyInputGivesNoSections() {
        assertEquals(0, monthSections(emptyList()).size)
    }

    @Test
    fun layoutUnitsUseSectionWidthsAndGaps() {
        val sections = monthSections(List(14) { LocalDate.of(2026, 10, 26).plusDays(it.toLong()) })
        assertEquals(1f, sectionWidthUnits(sections[0]), 0.001f)
        assertEquals(2f, sectionWidthUnits(sections[1]), 0.001f)
        assertEquals(0f, sectionStartUnits(sections, 0), 0.001f)
        assertEquals(1f + DEFAULT_GAP_UNITS, sectionStartUnits(sections, 1), 0.001f)
        assertEquals(3f + DEFAULT_GAP_UNITS, totalWidthUnits(sections), 0.001f)
    }

    @Test
    fun localColumnMapsInsideSection() {
        val sections = monthSections(List(14) { LocalDate.of(2026, 10, 26).plusDays(it.toLong()) })
        assertEquals(0, sections[0].localColumn(0))
        assertEquals(-1, sections[0].localColumn(1))
        assertEquals(0, sections[1].localColumn(0))
        assertEquals(1, sections[1].localColumn(1))
    }

    @Test
    fun cellXPlacesByCellMonth() {
        val sections = monthSections(List(14) { LocalDate.of(2026, 10, 26).plusDays(it.toLong()) })
        // Monday Oct 26 -> October section, x = 0
        assertEquals(0f, cellXUnits(sections, 0, LocalDate.of(2026, 10, 26))!!, 0.001f)
        // Wednesday Oct 28 is still October: same section, same x
        assertEquals(0f, cellXUnits(sections, 0, LocalDate.of(2026, 10, 28))!!, 0.001f)
        // Sunday Nov 1 — the 7th cube of the split week — starts the November section:
        // same row, shifted right into the new section
        assertEquals(1f + DEFAULT_GAP_UNITS, cellXUnits(sections, 0, LocalDate.of(2026, 11, 1))!!, 0.001f)
    }
}

class DateAtUnitTest {

    private val dates = List(14) { LocalDate.of(2026, 10, 26).plusDays(it.toLong()) }
    private val sections = monthSections(dates)

    @Test
    fun tapOnDrawnCellReturnsItsDate() {
        // Monday Oct 26, row 0, column 0
        assertEquals(LocalDate.of(2026, 10, 26), dateAtUnit(sections, dates, 0f, 0))
        // Wednesday Oct 28 sits in the same split-week column, row 2
        assertEquals(LocalDate.of(2026, 10, 28), dateAtUnit(sections, dates, 0.5f, 2))
        // Sunday Nov 1 is drawn in the November section (x = 1 week + gap), row 6
        assertEquals(LocalDate.of(2026, 11, 1), dateAtUnit(sections, dates, 1f + DEFAULT_GAP_UNITS, 6))
    }

    @Test
    fun tapOnPhantomSlotOfSplitWeekReturnsNull() {
        // Sunday slot of the October section column is empty: Nov 1 is drawn in November
        assertEquals(null, dateAtUnit(sections, dates, 0.5f, 6))
        // Phantom Monday slot in the November section: Oct 26 is drawn in October
        assertEquals(null, dateAtUnit(sections, dates, 1f + DEFAULT_GAP_UNITS, 0))
    }

    @Test
    fun tapOnSectionGapReturnsNull() {
        assertEquals(null, dateAtUnit(sections, dates, DEFAULT_GAP_UNITS, 3))
    }

    @Test
    fun tapOutsideWeekRowsReturnsNull() {
        // label strip row and negative row must not resolve to a date
        assertEquals(null, dateAtUnit(sections, dates, 0f, 7))
        assertEquals(null, dateAtUnit(sections, dates, 0f, -1))
    }

    @Test
    fun inverseOfCellXUnitsForEveryDrawnCell() {
        dates.forEachIndexed { index, date ->
            val x = cellXUnits(sections, index / 7, date)!!
            assertEquals(date, dateAtUnit(sections, dates, x + 0.5f, index % 7))
        }
    }
}
