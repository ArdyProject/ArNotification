package com.arnotif.proultramax16.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.arnotif.proultramax16.ArNotificationApp
import com.arnotif.proultramax16.data.NotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class ArNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotif = sbn ?: return
        val pkg = statusBarNotif.packageName ?: return

        // Abaikan notifikasi dari ArNotification sendiri
        if (pkg == applicationContext.packageName) return

        val notification = statusBarNotif.notification ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val bodyText = (bigText?.takeIf { it.isNotEmpty() } ?: normalText).orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

        // Lewati notifikasi sistem kosong tanpa teks
        if (title.isEmpty() && bodyText.isEmpty()) return

        // Lewati progress bar / foreground service berjalan yang berisik kecuali punya teks jelas
        if (statusBarNotif.isOngoing && pkg == "android") return

        val timestamp = statusBarNotif.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()
        val dayKey = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()

        val appLabel = resolveAppLabel(pkg)
        val category = notification.category ?: "general"

        val entity = NotificationEntity(
            packageName = pkg,
            appName = appLabel,
            title = title.ifEmpty { appLabel },
            text = bodyText.ifEmpty { "(Tanpa isi pesan)" },
            subText = subText,
            category = category,
            timestamp = timestamp,
            dayKey = dayKey,
            notificationKey = statusBarNotif.key.orEmpty(),
            isOngoing = statusBarNotif.isOngoing,
            isRead = false
        )

        val repo = (application as ArNotificationApp).repository
        serviceScope.launch {
            repo.saveIncoming(entity)
        }
    }

    private fun resolveAppLabel(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            packageName
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun isPermissionGranted(context: Context): Boolean {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val componentName = ComponentName(context, ArNotificationListenerService::class.java)
            return enabledListeners.split(':').any {
                it.equals(componentName.flattenToString(), ignoreCase = true) ||
                    it.contains(context.packageName)
            }
        }
    }
}
