package com.arnotif.proultramax16.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.arnotif.proultramax16.ArNotificationApp
import com.arnotif.proultramax16.data.NotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class ArNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        if (isPermissionGranted(this)) {
            VaultKeepAliveService.start(this)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        VaultKeepAliveService.start(this)
        syncCurrentlyActiveNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
        requestRebindSafe(this)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        requestRebindSafe(this)
        VaultKeepAliveService.start(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotif = sbn ?: return
        processStatusBarNotification(statusBarNotif)
    }

    private fun syncCurrentlyActiveNotifications() {
        serviceScope.launch {
            try {
                val active = activeNotifications ?: return@launch
                for (sbn in active) {
                    processStatusBarNotification(sbn)
                }
            } catch (_: Exception) {
                // Abaikan jika sistem belum siap memberikan daftar aktif
            }
        }
    }

    private fun processStatusBarNotification(statusBarNotif: StatusBarNotification) {
        val pkg = statusBarNotif.packageName ?: return

        // Abaikan notifikasi keep-alive milik ArNotification sendiri agar tidak mengotori arsip
        if (pkg == applicationContext.packageName && statusBarNotif.id == VaultKeepAliveService.NOTIFICATION_ID) {
            return
        }

        val notification = statusBarNotif.notification ?: return
        val extras = notification.extras ?: Bundle.EMPTY

        val title = (extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()).orEmpty()

        val messagesText = extractMessagingStyleText(extras)
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val textLines = extractTextLines(extras)
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val ticker = notification.tickerText?.toString()?.trim()

        val bodyText = (
            messagesText?.takeIf { it.isNotEmpty() }
                ?: bigText?.takeIf { it.isNotEmpty() }
                ?: textLines?.takeIf { it.isNotEmpty() }
                ?: normalText?.takeIf { it.isNotEmpty() }
                ?: ticker?.takeIf { it.isNotEmpty() }
            ).orEmpty()

        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()

        // Lewati notifikasi sistem kosong tanpa teks sama sekali
        if (title.isEmpty() && bodyText.isEmpty()) return

        // Lewati notifikasi progres sistem bawaan Android yang sangat bising
        if (statusBarNotif.isOngoing && pkg == "android" && bodyText.isEmpty()) return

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

    private fun extractMessagingStyleText(extras: Bundle): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return null
        return try {
            @Suppress("DEPRECATION")
            val parcelables = extras.getParcelableArray(Notification.EXTRA_MESSAGES) ?: return null
            parcelables.mapNotNull { item ->
                val bundle = item as? Bundle ?: return@mapNotNull null
                val msgText = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
                val sender = bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
                when {
                    sender.isNotEmpty() && msgText.isNotEmpty() -> "$sender: $msgText"
                    msgText.isNotEmpty() -> msgText
                    else -> null
                }
            }.joinToString("\n").takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractTextLines(extras: Bundle): String? {
        return try {
            extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
                ?.mapNotNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
                ?.joinToString("\n")
                ?.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
    }

    private fun resolveAppLabel(packageName: String): String {
        if (packageName == applicationContext.packageName) return "ArNotification"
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
        _isConnected.value = false
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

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

        fun requestRebindSafe(context: Context) {
            if (!isPermissionGranted(context)) return
            try {
                val componentName = ComponentName(context, ArNotificationListenerService::class.java)
                requestRebind(componentName)
            } catch (_: Exception) {
                // Abaikan jika sistem menolak sementara
            }
        }
    }
}
