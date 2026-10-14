package com.daygrid.app.data.repo

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.widgetDataStore by preferencesDataStore(name = "widget_bindings")

/** Maps home-screen widget ids to habit ids; backed by DataStore. */
@Singleton
class WidgetBindings @Inject constructor(@ApplicationContext private val context: Context) {

    private fun key(widgetId: Int) = stringPreferencesKey("widget_$widgetId")

    suspend fun bind(widgetId: Int, habitId: Long) {
        context.widgetDataStore.edit { prefs -> prefs[key(widgetId)] = habitId.toString() }
    }

    suspend fun habitIdFor(widgetId: Int): Long? =
        context.widgetDataStore.data.first()[key(widgetId)]?.toLong()

    suspend fun widgetIdsFor(habitId: Long): List<Int> =
        all().filterValues { it == habitId }.keys.toList()

    suspend fun all(): Map<Int, Long> =
        context.widgetDataStore.data.first().asMap().entries.associate { (k, v) ->
            k.name.removePrefix("widget_").toInt() to v.toString().toLong()
        }

    suspend fun unbind(widgetId: Int) {
        context.widgetDataStore.edit { prefs -> prefs.remove(key(widgetId)) }
    }
}
