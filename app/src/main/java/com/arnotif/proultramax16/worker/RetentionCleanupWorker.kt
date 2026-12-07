package com.arnotif.proultramax16.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arnotif.proultramax16.ArNotificationApp

class RetentionCleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val app = applicationContext as ArNotificationApp
            app.repository.pruneExpired()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
