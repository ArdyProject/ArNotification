package com.arnotif.proultramax16.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arnotif.proultramax16.ArNotificationApp
import com.arnotif.proultramax16.service.ArNotificationListenerService
import com.arnotif.proultramax16.service.VaultKeepAliveService

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON"
        ) {
            val app = context.applicationContext as? ArNotificationApp
            app?.scheduleKeepAliveWatchdog()

            if (ArNotificationListenerService.isPermissionGranted(context)) {
                VaultKeepAliveService.start(context)
                ArNotificationListenerService.requestRebindSafe(context)
            }
        }
    }
}
