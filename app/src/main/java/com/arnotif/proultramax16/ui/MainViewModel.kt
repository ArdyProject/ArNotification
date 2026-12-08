package com.arnotif.proultramax16.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arnotif.proultramax16.ArNotificationApp
import com.arnotif.proultramax16.R
import com.arnotif.proultramax16.data.AppSummaryTuple
import com.arnotif.proultramax16.data.DailySummaryTuple
import com.arnotif.proultramax16.data.NotificationEntity
import com.arnotif.proultramax16.service.ArNotificationListenerService
import com.arnotif.proultramax16.service.VaultKeepAliveService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultGroupingMode {
    DAILY,
    BY_APP,
    ALL
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ArNotificationApp).repository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _groupingMode = MutableStateFlow(VaultGroupingMode.DAILY)
    val groupingMode: StateFlow<VaultGroupingMode> = _groupingMode.asStateFlow()

    private val _selectedDayKey = MutableStateFlow<String?>(null)
    val selectedDayKey: StateFlow<String?> = _selectedDayKey.asStateFlow()

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage.asStateFlow()

    private val _isListenerGranted = MutableStateFlow(
        ArNotificationListenerService.isPermissionGranted(application)
    )
    val isListenerGranted: StateFlow<Boolean> = _isListenerGranted.asStateFlow()

    val isListenerConnected: StateFlow<Boolean> = ArNotificationListenerService.isConnected
    val isKeepAliveRunning: StateFlow<Boolean> = VaultKeepAliveService.isRunning

    private val _isBatteryOptimizedIgnored = MutableStateFlow(checkBatteryIgnored(application))
    val isBatteryOptimizedIgnored: StateFlow<Boolean> = _isBatteryOptimizedIgnored.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<NotificationEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allNotifications
            } else {
                repository.searchNotifications(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dailySummaries: StateFlow<List<DailySummaryTuple>> = repository.dailySummaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val appSummaries: StateFlow<List<AppSummaryTuple>> = repository.appSummaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun refreshSystemStates() {
        val ctx = getApplication<Application>()
        val granted = ArNotificationListenerService.isPermissionGranted(ctx)
        _isListenerGranted.value = granted
        _isBatteryOptimizedIgnored.value = checkBatteryIgnored(ctx)
        if (granted) {
            VaultKeepAliveService.start(ctx)
            ArNotificationListenerService.requestRebindSafe(ctx)
        }
    }

    fun forceRebindAndStartBackground() {
        val ctx = getApplication<Application>()
        if (ArNotificationListenerService.isPermissionGranted(ctx)) {
            VaultKeepAliveService.start(ctx)
            ArNotificationListenerService.requestRebindSafe(ctx)
        }
        refreshSystemStates()
    }

    fun sendTestNotification() {
        val ctx = getApplication<Application>()
        val manager = ctx.getSystemService(NotificationManager::class.java) ?: return
        val channelId = "arnotif_test_channel"
        if (manager.getNotificationChannel(channelId) == null) {
            val ch = NotificationChannel(
                channelId,
                "Uji Tangkap Notifikasi",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(ch)
        }
        val notif = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(R.drawable.ic_notif_status)
            .setContentTitle("Uji Tangkap ArNotification")
            .setContentText("Jika pesan ini muncul di daftar riwayat, berarti NotificationListenerService berfungsi penuh.")
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(9901, notif)
        } catch (_: SecurityException) {
            // Izin POST_NOTIFICATIONS belum diberikan
        }
    }

    private fun checkBatteryIgnored(ctx: Application): Boolean {
        val pm = ctx.getSystemService(PowerManager::class.java) ?: return false
        return pm.isIgnoringBatteryOptimizations(ctx.packageName)
    }

    fun setGroupingMode(mode: VaultGroupingMode) {
        _groupingMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDayKey(dayKey: String?) {
        _selectedDayKey.value = dayKey
    }

    fun selectPackage(pkg: String?) {
        _selectedPackage.value = if (_selectedPackage.value == pkg) null else pkg
    }

    fun markAsRead(id: Long) {
        viewModelScope.launch { repository.markAsRead(id) }
    }

    fun markAllRead() {
        viewModelScope.launch { repository.markAllRead() }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    fun pruneExpiredNow() {
        viewModelScope.launch { repository.pruneExpired() }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }
}
