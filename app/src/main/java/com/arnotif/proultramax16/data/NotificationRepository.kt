package com.arnotif.proultramax16.data

import kotlinx.coroutines.flow.Flow

class NotificationRepository(private val dao: NotificationDao) {

    companion object {
        const val RETENTION_DAYS = 30L
        const val RETENTION_MILLIS = RETENTION_DAYS * 24L * 60L * 60L * 1000L
        private const val DEDUP_WINDOW_MILLIS = 2_500L
    }

    val allNotifications: Flow<List<NotificationEntity>> = dao.observeAll()
    val dailySummaries: Flow<List<DailySummaryTuple>> = dao.observeDailySummaries()
    val appSummaries: Flow<List<AppSummaryTuple>> = dao.observeAppSummaries()

    fun searchNotifications(query: String): Flow<List<NotificationEntity>> {
        return dao.search(query.trim())
    }

    suspend fun saveIncoming(entity: NotificationEntity) {
        val recentCount = dao.countRecentDuplicate(
            packageName = entity.packageName,
            title = entity.title,
            text = entity.text,
            sinceTimestamp = entity.timestamp - DEDUP_WINDOW_MILLIS
        )
        if (recentCount == 0) {
            dao.insert(entity)
        }
        pruneExpired()
    }

    suspend fun pruneExpired(nowMillis: Long = System.currentTimeMillis()): Int {
        val cutoff = nowMillis - RETENTION_MILLIS
        return dao.deleteOlderThan(cutoff)
    }

    suspend fun markAsRead(id: Long) = dao.markAsRead(id)

    suspend fun markAllRead() = dao.markAllRead()

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
