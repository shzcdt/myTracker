package com.daygrid.app.domain

import com.daygrid.app.data.model.HabitType

enum class CellLevel { EMPTY, L1, L2, L3, L4 }

fun levelFor(type: HabitType, value: Double?, dailyGoal: Double?): CellLevel {
    if (value == null || value <= 0.0) return CellLevel.EMPTY
    return when (type) {
        HabitType.BOOLEAN -> CellLevel.L4
        HabitType.QUANTITATIVE -> {
            val goal = dailyGoal
            if (goal == null || goal <= 0.0) return CellLevel.L4
            val p = value / goal
            when {
                p >= 1.0 -> CellLevel.L4
                p >= 0.75 -> CellLevel.L3
                p >= 0.5 -> CellLevel.L2
                else -> CellLevel.L1
            }
        }
    }
}
