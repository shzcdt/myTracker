package com.daygrid.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitQuickStepTest {

    private fun habit(goal: Double?, step: Double?) = Habit(
        id = 1,
        name = "water",
        type = HabitType.QUANTITATIVE,
        colorSchemeId = "blue",
        dailyGoal = goal,
        archived = false,
        quickStep = step,
    )

    @Test
    fun `explicit positive step wins`() {
        assertEquals(0.25, habit(2.0, 0.25).effectiveQuickStep(), 1e-9)
    }

    @Test
    fun `invalid explicit step falls back to goal over eight`() {
        assertEquals(0.25, habit(2.0, -1.0).effectiveQuickStep(), 1e-9)
        assertEquals(0.25, habit(2.0, Double.NaN).effectiveQuickStep(), 1e-9)
    }

    @Test
    fun `null step falls back to goal over eight`() {
        assertEquals(0.25, habit(2.0, null).effectiveQuickStep(), 1e-9)
    }

    @Test
    fun `no goal and no step falls back to one`() {
        assertEquals(1.0, habit(null, null).effectiveQuickStep(), 1e-9)
    }
}
