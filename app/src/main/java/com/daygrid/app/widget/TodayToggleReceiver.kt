package com.daygrid.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.data.db.EntryDao
import com.daygrid.app.data.model.HabitType
import com.daygrid.app.data.repo.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Toggle button of the "Today" widget for a boolean habit: marks/unmarks
 * today without opening the app, then refreshes every widget.
 */
@AndroidEntryPoint
class TodayToggleReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: HabitRepository
    @Inject lateinit var entryDao: EntryDao
    @Inject lateinit var timeProvider: TimeProvider
    @Inject lateinit var updater: WidgetUpdater

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        if (habitId <= 0L) return
        launchAsync {
            val habit = repository.habit(habitId) ?: return@launchAsync
            if (habit.archived || habit.type != HabitType.BOOLEAN) return@launchAsync
            val today = timeProvider.today().toEpochDay()
            val marked = entryDao.forHabit(habitId).any { it.epochDay == today }
            repository.setEntry(habitId, today, if (marked) null else 1.0)
            updater.updateHabitWidgets(habitId)
            updater.updateAllToday()
        }
    }

    companion object {
        const val EXTRA_HABIT_ID = "habitId"
        const val ACTION_TOGGLE = "com.daygrid.app.action.TODAY_TOGGLE"
    }
}
