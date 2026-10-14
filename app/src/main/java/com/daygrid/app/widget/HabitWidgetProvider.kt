package com.daygrid.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import com.daygrid.app.data.repo.WidgetBindings
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HabitWidgetProvider : AppWidgetProvider() {

    @Inject lateinit var updater: WidgetUpdater
    @Inject lateinit var bindings: WidgetBindings

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        launchAsync { updater.updateProvided(appWidgetIds) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        launchAsync { updater.updateOne(appWidgetId) }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        launchAsync { appWidgetIds.forEach { bindings.unbind(it) } }
    }
}
