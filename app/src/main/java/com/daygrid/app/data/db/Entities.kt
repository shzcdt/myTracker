package com.daygrid.app.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: HabitType,
    val colorSchemeId: String,
    val dailyGoal: Double?,
    val archived: Boolean = false,
    val createdAt: Long,
    val iconId: String = Habit.DEFAULT_ICON_ID,
    val quickStep: Double? = null,
)

@Entity(
    tableName = "entries",
    primaryKeys = ["habitId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("epochDay")],
)
data class EntryEntity(
    val habitId: Long,
    val epochDay: Long,
    val value: Double,
)

fun HabitEntity.toDomain() = Habit(
    id = id,
    name = name,
    type = type,
    colorSchemeId = colorSchemeId,
    dailyGoal = dailyGoal,
    archived = archived,
    iconId = iconId,
    quickStep = quickStep,
)
