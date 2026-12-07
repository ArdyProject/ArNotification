package com.arnotif.proultramax16.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class DailySummaryTuple(
    val dayKey: String,
    val totalCount: Int,
    val unreadCount: Int,
    val latestTimestamp: Long
)

data class AppSummaryTuple(
    val packageName: String,
    val appName: String,
    val totalCount: Int,
    val unreadCount: Int,
    val latestTimestamp: Long
)

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NotificationEntity): Long

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC LIMIT 1500")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT dayKey,
               COUNT(*) AS totalCount,
               SUM(CASE WHEN isRead = 0 THEN 1 ELSE 0 END) AS unreadCount,
               MAX(timestamp) AS latestTimestamp
        FROM notifications
        GROUP BY dayKey
        ORDER BY dayKey DESC
        """
    )
    fun observeDailySummaries(): Flow<List<DailySummaryTuple>>

    @Query(
        """
        SELECT packageName,
               appName,
               COUNT(*) AS totalCount,
               SUM(CASE WHEN isRead = 0 THEN 1 ELSE 0 END) AS unreadCount,
               MAX(timestamp) AS latestTimestamp
        FROM notifications
        GROUP BY packageName
        ORDER BY latestTimestamp DESC
        """
    )
    fun observeAppSummaries(): Flow<List<AppSummaryTuple>>

    @Query(
        """
        SELECT * FROM notifications
        WHERE title LIKE '%' || :query || '%'
           OR text LIKE '%' || :query || '%'
           OR appName LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
        LIMIT 500
        """
    )
    fun search(query: String): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM notifications
        WHERE packageName = :packageName
          AND title = :title
          AND text = :text
          AND timestamp >= :sinceTimestamp
        """
    )
    suspend fun countRecentDuplicate(
        packageName: String,
        title: String,
        text: String,
        sinceTimestamp: Long
    ): Int

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notifications WHERE timestamp < :cutoffMillis")
    suspend fun deleteOlderThan(cutoffMillis: Long): Int

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}
