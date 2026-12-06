package com.daygrid.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Home-screen widget showing today's habit summary with quick actions. */
@AndroidEntryPoint
class TodayWidgetProvider : AppWidgetProvider() {

    @Inject lateinit var updater: WidgetUpdater

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        launchAsync { updater.updateAllToday() }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        launchAsync { updater.updateAllToday() }
    }
}
