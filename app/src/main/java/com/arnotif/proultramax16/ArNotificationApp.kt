package com.arnotif.proultramax16

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.arnotif.proultramax16.data.ArNotifDatabase
import com.arnotif.proultramax16.data.NotificationRepository
import com.arnotif.proultramax16.worker.RetentionCleanupWorker
import java.util.concurrent.TimeUnit

class ArNotificationApp : Application() {

    val database: ArNotifDatabase by lazy {
        ArNotifDatabase.getInstance(this)
    }

    val repository: NotificationRepository by lazy {
        NotificationRepository(database.notificationDao())
    }

    override fun onCreate() {
        super.onCreate()
        scheduleDailyRetentionCleanup()
    }

    private fun scheduleDailyRetentionCleanup() {
        val cleanupWork = PeriodicWorkRequestBuilder<RetentionCleanupWorker>(
            24, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "arnotif_30_day_retention",
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupWork
        )
    }
}
