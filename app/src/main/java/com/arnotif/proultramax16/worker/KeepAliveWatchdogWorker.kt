package com.arnotif.proultramax16.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arnotif.proultramax16.service.ArNotificationListenerService
import com.arnotif.proultramax16.service.VaultKeepAliveService

class KeepAliveWatchdogWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (ArNotificationListenerService.isPermissionGranted(applicationContext)) {
            VaultKeepAliveService.start(applicationContext)
            ArNotificationListenerService.requestRebindSafe(applicationContext)
        }
        return Result.success()
    }
}
