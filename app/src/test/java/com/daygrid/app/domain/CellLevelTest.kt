package com.daygrid.app.domain

import com.daygrid.app.data.model.HabitType
import org.junit.Assert.assertEquals
import org.junit.Test

class CellLevelTest {

    @Test
    fun `boolean marked goes to L4`() {
        assertEquals(CellLevel.L4, levelFor(HabitType.BOOLEAN, 1.0, null))
    }

    @Test
    fun `missing or zero value is empty`() {
        assertEquals(CellLevel.EMPTY, levelFor(HabitType.BOOLEAN, null, null))
        assertEquals(CellLevel.EMPTY, levelFor(HabitType.QUANTITATIVE, 0.0, 8.0))
        assertEquals(CellLevel.EMPTY, levelFor(HabitType.QUANTITATIVE, null, 8.0))
    }

    @Test
    fun `quantitative buckets by ratio to goal`() {
        val goal = 8.0
        assertEquals(CellLevel.L1, levelFor(HabitType.QUANTITATIVE, 0.1, goal))
        assertEquals(CellLevel.L1, levelFor(HabitType.QUANTITATIVE, 3.9, goal))
        assertEquals(CellLevel.L2, levelFor(HabitType.QUANTITATIVE, 4.0, goal))
        assertEquals(CellLevel.L2, levelFor(HabitType.QUANTITATIVE, 5.9, goal))
        assertEquals(CellLevel.L3, levelFor(HabitType.QUANTITATIVE, 6.0, goal))
        assertEquals(CellLevel.L3, levelFor(HabitType.QUANTITATIVE, 7.9, goal))
        assertEquals(CellLevel.L4, levelFor(HabitType.QUANTITATIVE, 8.0, goal))
        assertEquals(CellLevel.L4, levelFor(HabitType.QUANTITATIVE, 10.0, goal))
    }

    @Test
    fun `quantitative without goal falls back to L4`() {
        assertEquals(CellLevel.L4, levelFor(HabitType.QUANTITATIVE, 5.0, null))
    }
}
