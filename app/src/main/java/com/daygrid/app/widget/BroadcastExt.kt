package com.daygrid.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Runs [work] off the main thread and keeps the receiver alive until done. */
fun BroadcastReceiver.launchAsync(work: suspend () -> Unit) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
        try {
            work()
        } catch (t: Throwable) {
            Log.e("Daygrid", "Background work failed", t)
        } finally {
            pendingResult.finish()
        }
    }
}
