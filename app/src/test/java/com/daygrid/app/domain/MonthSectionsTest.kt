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
