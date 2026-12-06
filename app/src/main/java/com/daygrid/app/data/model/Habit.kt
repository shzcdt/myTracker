package com.daygrid.app.data.model

enum class HabitType {
    BOOLEAN,
    QUANTITATIVE,
}

data class Habit(
    val id: Long,
    val name: String,
    val type: HabitType,
    val colorSchemeId: String,
    val dailyGoal: Double?,
    val archived: Boolean,
    val iconId: String = DEFAULT_ICON_ID,
    val quickStep: Double? = null,
) {
    /** Step used by the quick-add control; falls back to an eighth of the goal. */
    fun effectiveQuickStep(): Double {
        quickStep?.let { if (it > 0.0 && it.isFinite()) return it }
        val goal = dailyGoal
        if (goal != null && goal > 0.0 && goal.isFinite()) return goal / 8.0
        return 1.0
    }

    companion object {
        const val DEFAULT_ICON_ID = "star"
    }
}
