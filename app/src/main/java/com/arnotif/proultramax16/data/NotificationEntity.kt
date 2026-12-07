package com.arnotif.proultramax16.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["dayKey"]),
        Index(value = ["packageName"]),
        Index(value = ["timestamp"])
    ]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val subText: String = "",
    val category: String = "general",
    val timestamp: Long,
    val dayKey: String,
    val notificationKey: String = "",
    val isOngoing: Boolean = false,
    val isRead: Boolean = false
)
