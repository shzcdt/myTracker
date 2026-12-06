package com.daygrid.app.data.repo

import com.daygrid.app.core.TimeProvider
import com.daygrid.app.data.db.EntryDao
import com.daygrid.app.data.db.EntryEntity
import com.daygrid.app.data.db.HabitDao
import com.daygrid.app.data.db.HabitEntity
import com.daygrid.app.data.db.toDomain
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.model.HabitType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val entryDao: EntryDao,
    private val timeProvider: TimeProvider,
) {
    private val _mutations = MutableSharedFlow<Long>(extraBufferCapacity = 64)

    /** Emits habitId after every data change; collected to refresh widgets. */
    val mutations: SharedFlow<Long> = _mutations

    fun observeActive(): Flow<List<Habit>> =
        habitDao.observeActive().map { list -> list.map { it.toDomain() } }

    fun observeArchived(): Flow<List<Habit>> =
        habitDao.observeArchived().map { list -> list.map { it.toDomain() } }

    fun observeHabit(id: Long): Flow<Habit?> =
        habitDao.observeById(id).map { it?.toDomain() }

    fun observeEntries(habitId: Long): Flow<Map<Long, Double>> =
        entryDao.observeForHabit(habitId).map { list -> list.associate { it.epochDay to it.value } }

    fun observeRecentEntries(daysBack: Long): Flow<Map<Long, Map<Long, Double>>> {
        val since = timeProvider.today().minusDays(daysBack).toEpochDay()
        return entryDao.observeSince(since).map { list ->
            list.groupBy({ it.habitId }, { it.epochDay to it.value })
                .mapValues { (_, pairs) -> pairs.toMap() }
        }
    }

    suspend fun habit(id: Long): Habit? = habitDao.byId(id)?.toDomain()

    suspend fun activeHabits(): List<Habit> = habitDao.active().map { it.toDomain() }

    suspend fun save(
        id: Long = 0,
        name: String,
        type: HabitType,
        colorSchemeId: String,
        dailyGoal: Double?,
        iconId: String = Habit.DEFAULT_ICON_ID,
        quickStep: Double? = null,
    ): Long {
        require(name.isNotBlank()) { "Habit name must not be blank" }
        require(type != HabitType.QUANTITATIVE || (dailyGoal != null && dailyGoal > 0.0 && dailyGoal.isFinite())) {
            "QUANTITATIVE habit requires a positive finite daily goal"
        }
        require(quickStep == null || (quickStep > 0.0 && quickStep.isFinite())) {
            "Quick step must be a positive finite number"
        }
        val existing = if (id != 0L) habitDao.byId(id) else null
        val entity = HabitEntity(
            id = id,
            name = name.trim(),
            type = type,
            colorSchemeId = colorSchemeId,
            dailyGoal = dailyGoal,
            archived = existing?.archived ?: false,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            iconId = iconId.ifBlank { Habit.DEFAULT_ICON_ID },
            quickStep = quickStep,
        )
        val savedId = habitDao.upsert(entity)
        _mutations.emit(if (id == 0L) savedId else id)
        return if (id == 0L) savedId else id
    }

    suspend fun setEntry(habitId: Long, epochDay: Long, value: Double?) {
        require(epochDay <= timeProvider.today().toEpochDay()) { "Cannot write entries for future days" }
        require(value == null || (value > 0.0 && value.isFinite())) {
            "Entry value must be a positive finite number"
        }
        if (value == null || value <= 0.0) {
            entryDao.delete(habitId, epochDay)
        } else {
            entryDao.upsert(EntryEntity(habitId, epochDay, value))
        }
        _mutations.emit(habitId)
    }

    suspend fun setArchived(habitId: Long, archived: Boolean) {
        val habit = habitDao.byId(habitId) ?: return
        habitDao.upsert(habit.copy(archived = archived))
        _mutations.emit(habitId)
    }

    suspend fun delete(habitId: Long) {
        habitDao.delete(habitId)
        _mutations.emit(habitId)
    }
}
