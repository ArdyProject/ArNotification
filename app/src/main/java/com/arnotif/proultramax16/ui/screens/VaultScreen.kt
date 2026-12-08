package com.arnotif.proultramax16.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnotif.proultramax16.data.AppSummaryTuple
import com.arnotif.proultramax16.data.DailySummaryTuple
import com.arnotif.proultramax16.data.NotificationEntity
import com.arnotif.proultramax16.ui.MainViewModel
import com.arnotif.proultramax16.ui.VaultGroupingMode
import com.arnotif.proultramax16.ui.components.ArLogo
import com.arnotif.proultramax16.ui.theme.HairlineStroke
import com.arnotif.proultramax16.ui.theme.MutedSlate
import com.arnotif.proultramax16.ui.theme.ObsidianCanvas
import com.arnotif.proultramax16.ui.theme.SignalAmber
import com.arnotif.proultramax16.ui.theme.SignalCrimson
import com.arnotif.proultramax16.ui.theme.SignalEmerald
import com.arnotif.proultramax16.ui.theme.VaultSurface
import com.arnotif.proultramax16.ui.theme.VaultSurfaceElevated
import com.arnotif.proultramax16.ui.theme.WarmCream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val notifications by viewModel.notifications.collectAsState()
    val dailySummaries by viewModel.dailySummaries.collectAsState()
    val appSummaries by viewModel.appSummaries.collectAsState()
    val groupingMode by viewModel.groupingMode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDayKey by viewModel.selectedDayKey.collectAsState()
    val selectedPackage by viewModel.selectedPackage.collectAsState()
    val isListenerGranted by viewModel.isListenerGranted.collectAsState()
    val isListenerConnected by viewModel.isListenerConnected.collectAsState()
    val isKeepAliveRunning by viewModel.isKeepAliveRunning.collectAsState()
    val isBatteryIgnored by viewModel.isBatteryOptimizedIgnored.collectAsState()

    var showSearch by remember { mutableStateOf(false) }
    var showBackgroundPanel by remember { mutableStateOf(false) }
    var inspectedNotification by remember { mutableStateOf<NotificationEntity?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val unreadTotal = remember(notifications) { notifications.count { !it.isRead } }

    Scaffold(
        containerColor = ObsidianCanvas,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianCanvas)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArLogo(size = 38.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ArNotification",
                                color = WarmCream,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    isListenerGranted && isListenerConnected ->
                                        "Latar Aktif · 30 Hari · ${notifications.size} arsip"
                                    isListenerGranted ->
                                        "Izin Aktif · Menghubungkan listener..."
                                    else ->
                                        "Izin belum aktif · Ketuk Latar"
                                },
                                color = if (isListenerGranted && isListenerConnected) SignalEmerald else SignalAmber,
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HeaderActionChip(
                            label = "Latar",
                            active = showBackgroundPanel || !isListenerGranted,
                            onClick = { showBackgroundPanel = !showBackgroundPanel }
                        )
                        HeaderActionChip(
                            label = if (showSearch) "Tutup" else "Cari",
                            active = showSearch,
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) viewModel.setSearchQuery("")
                            }
                        )
                        if (unreadTotal > 0) {
                            HeaderActionChip(
                                label = "Baca",
                                active = false,
                                onClick = { viewModel.markAllRead() }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                "Cari pengirim, aplikasi, atau isi notifikasi...",
                                color = MutedSlate,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = VaultSurface,
                            unfocusedContainerColor = VaultSurface,
                            focusedBorderColor = SignalAmber,
                            unfocusedBorderColor = HairlineStroke,
                            focusedTextColor = WarmCream,
                            unfocusedTextColor = WarmCream
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp)
                    )
                }

                // Segmented Grouping Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VaultSurface)
                        .border(1.dp, HairlineStroke, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GroupingTab(
                        title = "Harian (${dailySummaries.size})",
                        selected = groupingMode == VaultGroupingMode.DAILY,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setGroupingMode(VaultGroupingMode.DAILY) }
                    )
                    GroupingTab(
                        title = "Aplikasi (${appSummaries.size})",
                        selected = groupingMode == VaultGroupingMode.BY_APP,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.setGroupingMode(VaultGroupingMode.BY_APP) }
                    )
                    GroupingTab(
                        title = "Semua",
                        selected = groupingMode == VaultGroupingMode.ALL,
                        modifier = Modifier.weight(0.75f),
                        onClick = { viewModel.setGroupingMode(VaultGroupingMode.ALL) }
                    )
                }

                HorizontalDivider(color = HairlineStroke, thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isListenerGranted || showBackgroundPanel || !isBatteryIgnored) {
                item {
                    BackgroundAndPermissionCard(
                        isListenerGranted = isListenerGranted,
                        isListenerConnected = isListenerConnected,
                        isKeepAliveRunning = isKeepAliveRunning,
                        isBatteryIgnored = isBatteryIgnored,
                        onOpenListenerSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        },
                        onOpenAppDetails = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        },
                        onRequestIgnoreBattery = {
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            } catch (_: Exception) {
                                context.startActivity(
                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        },
                        onRebindNow = { viewModel.forceRebindAndStartBackground() },
                        onSendTest = { viewModel.sendTestNotification() }
                    )
                }
            }

            // Retention Overview Strip
            item {
                RetentionStrip(
                    totalCount = notifications.size,
                    unreadCount = unreadTotal,
                    appCount = appSummaries.size,
                    onClearClick = { showClearConfirm = true }
                )
            }

            if (notifications.isEmpty()) {
                item {
                    EmptyVaultState(isListenerGranted = isListenerGranted)
                }
            } else {
                when (groupingMode) {
                    VaultGroupingMode.DAILY -> {
                        if (dailySummaries.isNotEmpty()) {
                            item {
                                DailyDateRail(
                                    summaries = dailySummaries,
                                    selectedDayKey = selectedDayKey,
                                    onSelectDay = { viewModel.selectDayKey(it) }
                                )
                            }
                        }

                        val filtered = if (selectedDayKey != null) {
                            notifications.filter { it.dayKey == selectedDayKey }
                        } else {
                            notifications
                        }

                        val grouped = filtered.groupBy { it.dayKey }
                        grouped.forEach { (dayKey, dayItems) ->
                            item(key = "hdr_$dayKey") {
                                DaySectionHeader(
                                    dayKey = dayKey,
                                    count = dayItems.size
                                )
                            }
                            items(dayItems, key = { it.id }) { item ->
                                NotificationChronoCard(
                                    item = item,
                                    onClick = {
                                        viewModel.markAsRead(item.id)
                                        inspectedNotification = item
                                    }
                                )
                            }
                        }
                    }

                    VaultGroupingMode.BY_APP -> {
                        items(appSummaries, key = { it.packageName }) { summary ->
                            val isExpanded = selectedPackage == summary.packageName
                            val appItems = remember(notifications, summary.packageName) {
                                notifications.filter { it.packageName == summary.packageName }
                            }
                            AppClusterBlock(
                                summary = summary,
                                items = appItems,
                                expanded = isExpanded,
                                onToggleExpand = { viewModel.selectPackage(summary.packageName) },
                                onItemClick = { item ->
                                    viewModel.markAsRead(item.id)
                                    inspectedNotification = item
                                }
                            )
                        }
                    }

                    VaultGroupingMode.ALL -> {
                        items(notifications, key = { it.id }) { item ->
                            NotificationChronoCard(
                                item = item,
                                onClick = {
                                    viewModel.markAsRead(item.id)
                                    inspectedNotification = item
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    inspectedNotification?.let { notif ->
        ModalBottomSheet(
            onDismissRequest = { inspectedNotification = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = VaultSurface,
            contentColor = WarmCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppMonogramBadge(appName = notif.appName)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notif.appName,
                            color = WarmCream,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${notif.packageName} · ${formatFullTimestamp(notif.timestamp)}",
                            color = MutedSlate,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                HorizontalDivider(color = HairlineStroke)

                Text(
                    text = notif.title,
                    color = WarmCream,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    color = VaultSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HairlineStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = notif.text,
                        color = WarmCream,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                if (notif.subText.isNotEmpty()) {
                    Text(
                        text = "Info Tambahan: ${notif.subText}",
                        color = MutedSlate,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString("${notif.title}\n${notif.text}"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SignalAmber,
                            contentColor = ObsidianCanvas
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Salin Teks", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.deleteNotification(notif.id)
                            inspectedNotification = null
                        },
                        border = BorderStroke(1.dp, SignalCrimson.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Hapus")
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = VaultSurface,
            titleContentColor = WarmCream,
            textContentColor = MutedSlate,
            title = { Text("Bersihkan Riwayat Lokal?") },
            text = {
                Text("Semua arsip notifikasi yang tersimpan di database lokal akan dihapus permanen.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showClearConfirm = false
                    }
                ) {
                    Text("Hapus Semua", color = SignalCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Batal", color = WarmCream)
                }
            }
        )
    }
}

@Composable
private fun HeaderActionChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) SignalAmber else VaultSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (active) SignalAmber else HairlineStroke)
    ) {
        Text(
            text = label,
            color = if (active) ObsidianCanvas else WarmCream,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun GroupingTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) SignalAmber else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) ObsidianCanvas else MutedSlate,
            fontSize = 12.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BackgroundAndPermissionCard(
    isListenerGranted: Boolean,
    isListenerConnected: Boolean,
    isKeepAliveRunning: Boolean,
    isBatteryIgnored: Boolean,
    onOpenListenerSettings: () -> Unit,
    onOpenAppDetails: () -> Unit,
    onRequestIgnoreBattery: () -> Unit,
    onRebindNow: () -> Unit,
    onSendTest: () -> Unit
) {
    Surface(
        color = VaultSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isListenerGranted && isBatteryIgnored) HairlineStroke else SignalAmber.copy(alpha = 0.65f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Status Layanan & Latar Belakang",
                color = SignalAmber,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "1. Akses Notifikasi: ${if (isListenerGranted) "Diizinkan" else "Belum Aktif"} · " +
                    "Listener: ${if (isListenerConnected) "Terhubung" else "Menunggu"}",
                color = if (isListenerGranted && isListenerConnected) SignalEmerald else WarmCream,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )

            Text(
                text = "2. Layanan Latar Belakang: ${if (isKeepAliveRunning) "Aktif" else "Siaga"} · " +
                    "Baterai: ${if (isBatteryIgnored) "Bebas Optimasi" else "Masih Dibatasi"}",
                color = if (isKeepAliveRunning && isBatteryIgnored) SignalEmerald else MutedSlate,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )

            if (!isListenerGranted) {
                Text(
                    text = "Penting untuk Android 13+: Jika tombol ArNotification terkunci abu-abu di menu Akses Notifikasi, buka Info Aplikasi -> ketuk ikon titik tiga (⋮) kanan atas -> Izinkan setelan terbatas.",
                    color = WarmCream.copy(alpha = 0.9f),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenListenerSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalAmber,
                        contentColor = ObsidianCanvas
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (isListenerGranted) "Cek Akses Notif" else "Izinkan Notifikasi",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenAppDetails,
                    border = BorderStroke(1.dp, HairlineStroke),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Info Aplikasi",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isBatteryIgnored) {
                OutlinedButton(
                    onClick = onRequestIgnoreBattery,
                    border = BorderStroke(1.dp, SignalAmber.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalAmber),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bebaskan dari Penghemat Baterai (Wajib saat app ditutup)",
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRebindNow,
                    border = BorderStroke(1.dp, HairlineStroke),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hubungkan Ulang", fontSize = 12.sp, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSendTest,
                    border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalEmerald),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tes Tangkap Notif", fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun RetentionStrip(
    totalCount: Int,
    unreadCount: Int,
    appCount: Int,
    onClearClick: () -> Unit
) {
    Surface(
        color = VaultSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HairlineStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "$totalCount Tersimpan · $unreadCount Belum Dibaca · $appCount Aplikasi",
                    color = WarmCream,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SQLite Lokal · Auto-Hapus > 30 Hari",
                    color = MutedSlate,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            if (totalCount > 0) {
                Text(
                    text = "Bersihkan",
                    color = SignalCrimson,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onClearClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyDateRail(
    summaries: List<DailySummaryTuple>,
    selectedDayKey: String?,
    onSelectDay: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DateRailButton(
            label = "Semua Hari",
            count = summaries.sumOf { it.totalCount },
            selected = selectedDayKey == null,
            onClick = { onSelectDay(null) }
        )
        summaries.forEach { day ->
            DateRailButton(
                label = formatFriendlyDay(day.dayKey),
                count = day.totalCount,
                selected = selectedDayKey == day.dayKey,
                onClick = { onSelectDay(if (selectedDayKey == day.dayKey) null else day.dayKey) }
            )
        }
    }
}

@Composable
private fun DateRailButton(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) SignalAmber else VaultSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) SignalAmber else HairlineStroke)
    ) {
        Text(
            text = "$label ($count)",
            color = if (selected) ObsidianCanvas else WarmCream,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun DaySectionHeader(dayKey: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatFriendlyDay(dayKey),
            color = SignalAmber,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$dayKey · $count notifikasi",
            color = MutedSlate,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun AppClusterBlock(
    summary: AppSummaryTuple,
    items: List<NotificationEntity>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onItemClick: (NotificationEntity) -> Unit
) {
    Surface(
        color = VaultSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (expanded) SignalAmber.copy(alpha = 0.7f) else HairlineStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppMonogramBadge(appName = summary.appName)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.appName,
                        color = WarmCream,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary.packageName,
                        color = MutedSlate,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${summary.totalCount} notif",
                        color = SignalAmber,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = formatTimeOnly(summary.latestTimestamp),
                        color = MutedSlate,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VaultSurfaceElevated)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEach { item ->
                        NotificationChronoCard(
                            item = item,
                            onClick = { onItemClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationChronoCard(
    item: NotificationEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = VaultSurface,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, HairlineStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AppMonogramBadge(appName = item.appName)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.appName,
                        color = if (item.isRead) MutedSlate else SignalAmber,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTimeOnly(item.timestamp),
                        color = MutedSlate,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.title,
                    color = WarmCream,
                    fontSize = 14.sp,
                    fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.text,
                    color = MutedSlate,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AppMonogramBadge(appName: String) {
    val palette = listOf(
        Color(0xFFF59E0B),
        Color(0xFF10B981),
        Color(0xFF38BDF8),
        Color(0xFFA78BFA),
        Color(0xFFFB7185)
    )
    val accent = palette[abs(appName.hashCode()) % palette.size]
    val initials = appName.trim().take(2).uppercase()

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials.ifEmpty { "AR" },
            color = accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun EmptyVaultState(isListenerGranted: Boolean) {
    Surface(
        color = VaultSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArLogo(size = 52.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Belum Ada Arsip Notifikasi",
                color = WarmCream,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isListenerGranted) {
                    "Service aktif. Setiap notifikasi baru yang masuk akan otomatis dicatat ke database lokal hingga 30 hari."
                } else {
                    "Aktifkan izin akses notifikasi di atas agar ArNotification dapat mulai merekam riwayat."
                },
                color = MutedSlate,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

private fun formatFriendlyDay(dayKey: String): String {
    return try {
        val date = LocalDate.parse(dayKey)
        val today = LocalDate.now()
        when (date) {
            today -> "Hari Ini"
            today.minusDays(1) -> "Kemarin"
            else -> date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID")))
        }
    } catch (_: Exception) {
        dayKey
    }
}

private fun formatTimeOnly(timestamp: Long): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(formatter)
}

private fun formatFullTimestamp(timestamp: Long): String {
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss", Locale("id", "ID"))
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(formatter)
}
