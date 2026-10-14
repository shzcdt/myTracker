package com.daygrid.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.daygrid.app.data.db.AppDatabase
import com.daygrid.app.data.db.EntryDao
import com.daygrid.app.data.db.EntryEntity
import com.daygrid.app.data.db.HabitDao
import com.daygrid.app.data.db.HabitEntity
import com.daygrid.app.data.model.HabitType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HabitDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var habitDao: HabitDao
    private lateinit var entryDao: EntryDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        habitDao = db.habitDao()
        entryDao = db.entryDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun habit(name: String = "sleep", type: HabitType = HabitType.QUANTITATIVE) = HabitEntity(
        name = name,
        type = type,
        colorSchemeId = "green",
        dailyGoal = if (type == HabitType.QUANTITATIVE) 8.0 else null,
        createdAt = 0,
    )

    @Test
    fun upsertEntryReplacesSameDay() = runBlocking {
        val habitId = habitDao.upsert(habit())
        entryDao.upsert(EntryEntity(habitId, 100, 5.0))
        entryDao.upsert(EntryEntity(habitId, 100, 7.5))

        val entries = entryDao.forHabit(habitId)
        assertEquals(1, entries.size)
        assertEquals(7.5, entries.single().value, 0.0001)
    }

    @Test
    fun deleteHabitCascadesEntries() = runBlocking {
        val habitId = habitDao.upsert(habit())
        entryDao.upsert(EntryEntity(habitId, 100, 5.0))
        entryDao.upsert(EntryEntity(habitId, 101, 6.0))

        habitDao.delete(habitId)

        assertEquals(0, entryDao.forHabit(habitId).size)
    }

    @Test
    fun observeSinceFiltersOldEntries() = runBlocking {
        val habitId = habitDao.upsert(habit())
        entryDao.upsert(EntryEntity(habitId, 50, 5.0))
        entryDao.upsert(EntryEntity(habitId, 150, 6.0))

        val since = entryDao.observeSince(100).first()

        assertEquals(listOf(150L), since.map { it.epochDay })
    }

    @Test
    fun activeAndArchivedAreSeparated() = runBlocking {
        val activeId = habitDao.upsert(habit("active"))
        val archivedId = habitDao.upsert(habit("done"))
        habitDao.upsert(habitDao.byId(archivedId)!!.copy(archived = true))

        val activeIds = habitDao.observeActive().first().map { it.id }
        val archivedIds = habitDao.observeArchived().first().map { it.id }

        assertEquals(listOf(activeId), activeIds)
        assertEquals(listOf(archivedId), archivedIds)
    }
}
