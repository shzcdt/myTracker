package com.daygrid.app.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.daygrid.app.widget.WidgetUpdater
import com.daygrid.app.widget.launchAsync
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Main midnight trigger: the system sends DATE_CHANGED when the local date rolls over. */
@AndroidEntryPoint
class DateChangedReceiver : BroadcastReceiver() {

    @Inject lateinit var updater: WidgetUpdater

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_DATE_CHANGED) {
            launchAsync { updater.updateAll() }
        }
    }
}

/** Re-renders widgets after reboot or app update, restoring the periodic worker. */
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var updater: WidgetUpdater

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                launchAsync { updater.updateAll() }
            }
        }
    }
}
