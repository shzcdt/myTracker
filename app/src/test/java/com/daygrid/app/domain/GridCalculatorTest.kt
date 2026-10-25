package com.daygrid.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class GridCalculatorTest {

    // 2026-10-14 is a Wednesday
    private val today: LocalDate = LocalDate.of(2026, 10, 14)

    @Test
    fun `today is the last non-future day of the window`() {
        val cells = GridCalculator.cells(today, 53, DayOfWeek.MONDAY)
        assertEquals(today, cells.filter { it <= today }.max())
        // the rest of the current week column is padded with future days, GitHub-style
        assertTrue(cells.last() > today)
    }

    @Test
    fun `windowStart aligns to first day of week`() {
        assertEquals(DayOfWeek.MONDAY, GridCalculator.windowStart(today, 53, DayOfWeek.MONDAY).dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, GridCalculator.windowStart(today, 53, DayOfWeek.SUNDAY).dayOfWeek)
    }

    @Test
    fun `today sits in the last column`() {
        val columns = 53
        val cells = GridCalculator.cells(today, columns, DayOfWeek.MONDAY)
        val index = cells.indexOf(today)
        assertEquals(columns - 1, index / 7)
    }

    @Test
    fun `future cells are only the tail of the last column`() {
        val cells = GridCalculator.cells(today, 53, DayOfWeek.MONDAY)
        val offsetInColumn = ((today.dayOfWeek.value - DayOfWeek.MONDAY.value) + 7) % 7
        assertEquals(6 - offsetInColumn, cells.count { it > today })
    }

    @Test
    fun `window length is columns times seven`() {
        assertEquals(53 * 7, GridCalculator.cells(today, 53, DayOfWeek.MONDAY).size)
        assertEquals(12 * 7, GridCalculator.cells(today, 12, DayOfWeek.SUNDAY).size)
    }

    @Test
    fun `fitColumns fills the height and respects section gaps`() {
        val fdow = DayOfWeek.MONDAY
        // cell = 100; 19 weeks starting Mon Jun 8 span Jun..Oct (5 sections):
        // units = 19 + 4*1.5 = 25 -> exactly 2500px fits
        assertEquals(19, GridCalculator.fitColumns(today, 2500, 700, fdow))
        // 1500px: even 12 columns (4 sections -> 16.5 units = 1650px) do not fit -> clamped to minimum
        assertEquals(12, GridCalculator.fitColumns(today, 1500, 700, fdow))
        // degenerate height -> max columns
        assertEquals(53, GridCalculator.fitColumns(today, 1000, 0, fdow))
    }
}
