package com.daygrid.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.core.net.toUri
import com.daygrid.app.MainActivity
import com.daygrid.app.R
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.core.formatDouble
import com.daygrid.app.data.db.EntryDao
import com.daygrid.app.data.db.HabitDao
import com.daygrid.app.data.db.toDomain
import com.daygrid.app.data.model.Habit
import com.daygrid.app.data.repo.WidgetBindings
import com.daygrid.app.ui.components.IconCatalog
import com.daygrid.app.domain.GridCalculator
import com.daygrid.app.domain.Palettes
import com.daygrid.app.domain.buildDayCells
import com.daygrid.app.domain.firstDayOfWeek
import com.daygrid.app.ui.configure.HabitConfigureActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single write path for widget contents. Every trigger (data change, midnight,
 * boot, resize) ends up in [updateOne] or [updateAll].
 */
@Singleton
class WidgetUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bindings: WidgetBindings,
    private val habitDao: HabitDao,
    private val entryDao: EntryDao,
    private val timeProvider: TimeProvider,
) {
    private val renderer = GridBitmapRenderer()

    private val appWidgetManager: AppWidgetManager?
        get() = AppWidgetManager.getInstance(context)

    private val componentName = ComponentName(context, HabitWidgetProvider::class.java)
    private val todayComponentName = ComponentName(context, TodayWidgetProvider::class.java)

    suspend fun updateHabitWidgets(habitId: Long) {
        bindings.widgetIdsFor(habitId).forEach { widgetId -> updateOne(widgetId) }
    }

    suspend fun updateProvided(widgetIds: IntArray) {
        widgetIds.forEach { widgetId -> updateOne(widgetId) }
    }

    suspend fun updateAll() {
        appWidgetManager?.let { manager ->
            manager.getAppWidgetIds(componentName).forEach { widgetId -> updateOne(widgetId) }
        }
        updateAllToday()
    }

    /** Renders every placed "Today" summary widget. */
    suspend fun updateAllToday() {
        val manager = appWidgetManager ?: return
        val ids = manager.getAppWidgetIds(todayComponentName)
        if (ids.isEmpty()) return
        val today = timeProvider.today()
        val habits = habitDao.active().map { it.toDomain() }
        val entriesByHabit = habits.associate { habit ->
            habit.id to entryDao.forHabit(habit.id).associate { entry -> entry.epochDay to entry.value }
        }
        ids.forEach { widgetId ->
            manager.updateAppWidget(widgetId, todayViews(habits, entriesByHabit, today))
        }
    }

    private fun todayViews(
        habits: List<Habit>,
        entriesByHabit: Map<Long, Map<Long, Double>>,
        today: java.time.LocalDate,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_today)
        val marked = habits.count { entriesByHabit[it.id]?.containsKey(today.toEpochDay()) == true }

        views.setTextViewText(R.id.today_widget_title, context.getString(R.string.today))
        views.setTextViewText(
            R.id.today_widget_counter,
            context.getString(R.string.day_progress, marked, habits.size),
        )
        views.setProgressBar(R.id.today_widget_progress, habits.size.coerceAtLeast(1), marked, false)

        // Opening the widget itself leads to the app.
        views.setOnClickPendingIntent(
            R.id.today_widget_root,
            PendingIntent.getActivity(
                context,
                TODAY_OPEN_REQUEST_CODE,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )

        views.removeAllViews(R.id.today_widget_rows)
        if (habits.isEmpty()) {
            views.setTextViewText(R.id.today_widget_message, context.getString(R.string.widget_today_empty))
            views.setViewVisibility(R.id.today_widget_message, View.VISIBLE)
            return views
        }

        habits.take(MAX_TODAY_ROWS).forEach { habit ->
            val entries = entriesByHabit[habit.id].orEmpty()
            val markedToday = entries.containsKey(today.toEpochDay())
            val row = RemoteViews(context.packageName, R.layout.widget_today_row)

            row.setImageViewResource(R.id.row_icon, IconCatalog.res(habit.iconId))
            row.setInt(R.id.row_icon, "setColorFilter", context.getColor(R.color.widget_text))
            row.setTextViewText(R.id.row_name, habit.name)

            // Tap on the row opens the habit.
            row.setOnClickPendingIntent(
                R.id.row_name,
                PendingIntent.getActivity(
                    context,
                    (habit.id % 100_000).toInt(),
                    Intent(Intent.ACTION_VIEW, "daygrid://habit/${habit.id}".toUri(), context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )

            when (habit.type) {
                com.daygrid.app.data.model.HabitType.BOOLEAN -> {
                    row.setViewVisibility(R.id.row_value, View.GONE)
                    row.setTextViewText(
                        R.id.row_action,
                        context.getString(if (markedToday) R.string.marked else R.string.mark_today),
                    )
                }
                com.daygrid.app.data.model.HabitType.QUANTITATIVE -> {
                    row.setViewVisibility(R.id.row_value, View.VISIBLE)
                    val value = entries[today.toEpochDay()]
                    row.setTextViewText(
                        R.id.row_value,
                        (value?.let(::formatDouble) ?: "0") + " / " + habit.dailyGoal?.let(::formatDouble).orEmpty(),
                    )
                    row.setTextViewText(
                        R.id.row_action,
                        context.getString(R.string.quick_add_label, formatDouble(habit.effectiveQuickStep())),
                    )
                }
            }

            val actionIntent = when (habit.type) {
                com.daygrid.app.data.model.HabitType.BOOLEAN ->
                    Intent(context, TodayToggleReceiver::class.java)
                        .putExtra(TodayToggleReceiver.EXTRA_HABIT_ID, habit.id)
                com.daygrid.app.data.model.HabitType.QUANTITATIVE ->
                    Intent(context, TodayQuickAddReceiver::class.java)
                        .putExtra(TodayQuickAddReceiver.EXTRA_HABIT_ID, habit.id)
            }
            row.setOnClickPendingIntent(
                R.id.row_action,
                PendingIntent.getBroadcast(
                    context,
                    (habit.id % 100_000).toInt() + QUICK_ADD_REQUEST_OFFSET,
                    actionIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )

            views.addView(R.id.today_widget_rows, row)
        }

        val hidden = habits.size - MAX_TODAY_ROWS
        if (hidden > 0) {
            views.setTextViewText(R.id.today_widget_message, context.getString(R.string.more_habits, hidden))
            views.setViewVisibility(R.id.today_widget_message, View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.today_widget_message, View.GONE)
        }
        return views
    }

    suspend fun bindAndRender(widgetId: Int, habitId: Long) {
        bindings.bind(widgetId, habitId)
        updateOne(widgetId)
    }

    suspend fun updateOne(widgetId: Int) {
        val manager = appWidgetManager ?: return
        val habitId = bindings.habitIdFor(widgetId)
        val views = if (habitId == null) unconfiguredViews(widgetId) else habitViews(habitId, widgetId)
        manager.updateAppWidget(widgetId, views)
    }

    private suspend fun habitViews(habitId: Long, widgetId: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        val entity = habitDao.byId(habitId)

        if (entity == null) {
            // Habit was deleted: the provider cannot remove the widget itself,
            // so show a stub and lead the user to re-configuration.
            views.setTextViewText(R.id.widget_name, "")
            views.setTextViewText(R.id.widget_message, context.getString(R.string.widget_deleted))
            views.setViewVisibility(R.id.widget_message, View.VISIBLE)
            views.setImageViewBitmap(R.id.widget_grid, blankGridBitmap(widgetId))
            views.setOnClickPendingIntent(R.id.widget_root, configurePendingIntent(widgetId))
            return views
        }

        val habit = entity.toDomain()
        val darkTheme = isDarkTheme()
        val palette = Palettes.byId(habit.colorSchemeId)
        val entries = entryDao.forHabit(habitId).associate { it.epochDay to it.value }
        val today = timeProvider.today()
        val (widthPx, heightPx) = widgetSizePx(widgetId)
        val labelStrip = (heightPx * GridBitmapRenderer.MONTH_LABEL_SHARE).toInt()
        val columns = GridCalculator.fitColumns(today, widthPx, (heightPx - labelStrip).coerceAtLeast(1), firstDayOfWeek())
        val cells = buildDayCells(habit, entries, today, firstDayOfWeek(), columns)

        val bitmap = renderer.render(
            widthPx = widthPx,
            heightPx = heightPx,
            cells = cells,
            colors = palette.colors(darkTheme),
            todayRingColor = context.getColor(R.color.widget_today_ring),
            labelColor = context.getColor(R.color.widget_text_secondary),
            locale = java.util.Locale.getDefault(),
            today = today,
        )

        views.setTextViewText(
            R.id.widget_name,
            if (habit.archived) context.getString(R.string.widget_archived_name, habit.name) else habit.name,
        )
        views.setViewVisibility(R.id.widget_message, View.GONE)
        views.setImageViewBitmap(R.id.widget_grid, bitmap)
        views.setOnClickPendingIntent(R.id.widget_root, habitPendingIntent(habitId, widgetId))
        return views
    }

    private fun unconfiguredViews(widgetId: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)
        views.setTextViewText(R.id.widget_name, "")
        views.setTextViewText(R.id.widget_message, context.getString(R.string.widget_unconfigured))
        views.setViewVisibility(R.id.widget_message, View.VISIBLE)
        views.setImageViewBitmap(R.id.widget_grid, blankGridBitmap(widgetId))
        views.setOnClickPendingIntent(R.id.widget_root, configurePendingIntent(widgetId))
        return views
    }

    private fun widgetSizePx(widgetId: Int): Pair<Int, Int> {
        val manager = appWidgetManager
        val options: Bundle = manager?.getAppWidgetOptions(widgetId) ?: Bundle.EMPTY
        val density = context.resources.displayMetrics.density
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: DEFAULT_WIDTH_DP
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).takeIf { it > 0 } ?: DEFAULT_HEIGHT_DP
        return (widthDp * density).toInt() to (heightDp * density).toInt()
    }

    private fun blankGridBitmap(widgetId: Int): Bitmap {
        val (widthPx, heightPx) = widgetSizePx(widgetId)
        // Transparent placeholder; the scrim comes from the layout background.
        return Bitmap.createBitmap(widthPx.coerceAtLeast(1), heightPx.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    }

    private fun habitPendingIntent(habitId: Long, widgetId: Int): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, "daygrid://habit/$habitId".toUri(), context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            widgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun configurePendingIntent(widgetId: Int): PendingIntent {
        val intent = Intent(context, HabitConfigureActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        return PendingIntent.getActivity(
            context,
            widgetId + CONFIGURE_REQUEST_OFFSET,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun isDarkTheme(): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    companion object {
        const val DEFAULT_WIDTH_DP = 250
        const val DEFAULT_HEIGHT_DP = 110
        const val CONFIGURE_REQUEST_OFFSET = 1_000_000
        const val MAX_TODAY_ROWS = 4
        const val QUICK_ADD_REQUEST_OFFSET = 500_000
        const val TODAY_OPEN_REQUEST_CODE = 900_000
    }
}
