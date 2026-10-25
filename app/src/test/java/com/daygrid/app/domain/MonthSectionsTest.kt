package com.daygrid.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthSectionsTest {

    private fun oct(day: Int) = LocalDate.of(2026, 10, day)
    private fun nov(day: Int) = LocalDate.of(2026, 11, day)

    @Test
    fun singleMonthWindowGivesOneSection() {
        val sections = monthSections(starts(oct(5), oct(12), oct(19), oct(26)))
        assertEquals(1, sections.size)
        assertEquals(0, sections[0].firstCol)
        assertEquals(3, sections[0].lastCol)
        assertEquals(YearMonth.of(2026, 10), sections[0].month)
    }

    @Test
    fun monthBoundarySplitsSections() {
        val sections = monthSections(starts(oct(26), nov(2), nov(9), nov(16)))
        assertEquals(2, sections.size)
        assertEquals(0, sections[0].firstCol)
        assertEquals(0, sections[0].lastCol)
        assertEquals(YearMonth.of(2026, 10), sections[0].month)
        assertEquals(1, sections[1].firstCol)
        assertEquals(3, sections[1].lastCol)
        assertEquals(YearMonth.of(2026, 11), sections[1].month)
    }

    @Test
    fun emptyInputGivesNoSections() {
        assertEquals(0, monthSections(emptyList()).size)
    }

    @Test
    fun columnXCountsGapsToLeft() {
        val sections = monthSections(starts(oct(26), nov(2), nov(9), nov(16)))
        assertEquals(0f, columnX(0, sections))
        assertEquals(1f + DEFAULT_GAP_UNITS, columnX(1, sections))
        assertEquals(3f + DEFAULT_GAP_UNITS, columnX(3, sections))
    }

    @Test
    fun totalWidthUnitsAddsGapsBetweenSections() {
        val sections = monthSections(starts(oct(26), nov(2), nov(9), nov(16)))
        assertEquals(4f + DEFAULT_GAP_UNITS, totalWidthUnits(sections))
    }

    private fun starts(vararg dates: LocalDate) = dates.toList()
}
