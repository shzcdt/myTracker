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
)
