package com.daygrid.app.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.daygrid.app.widget.WidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Periodic safety net in case ACTION_DATE_CHANGED is delayed by the OEM or Doze. */
@HiltWorker
class WidgetRefreshWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val updater: WidgetUpdater,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        updater.updateAll()
        return Result.success()
    }
}
