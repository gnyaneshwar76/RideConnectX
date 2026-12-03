package com.eshwar.rideconnectx.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert
    suspend fun insert(notification: NotificationEntity): Long

    @Query("SELECT * FROM notifications WHERE ownerId = :owner ORDER BY createdAt DESC LIMIT 500")
    fun observeAll(owner: String): Flow<List<NotificationEntity>>

    /**
     * Today only: [since] = local midnight in epoch millis (compute it with java.time so a timezone change is safe).
     * An unread service reminder is shown until it is read (M19): it is raised once per service cycle and never again.
     */
    @Query(
        "SELECT * FROM notifications WHERE ownerId = :owner AND (createdAt >= :since OR (kind = 'SERVICE' AND unread = 1)) " +
            "ORDER BY createdAt DESC LIMIT 500"
    )
    fun observeSince(owner: String, since: Long): Flow<List<NotificationEntity>>

    /** Daily clear: everything before [midnight], for every owner. */
    @Query("DELETE FROM notifications WHERE createdAt < :midnight")
    suspend fun deleteBefore(midnight: Long)

    /**
     * Retention: rows older than [cutoff] and anything beyond the newest [keep] go. An unread service
     * reminder survives the cutoff (M19). Mirrors NotificationRepository.isPrunable.
     */
    @Query(
        "DELETE FROM notifications WHERE (createdAt < :cutoff AND NOT (kind = 'SERVICE' AND unread = 1)) OR id NOT IN " +
            "(SELECT id FROM notifications ORDER BY createdAt DESC, id DESC LIMIT :keep)"
    )
    suspend fun prune(cutoff: Long, keep: Int)

    @Query("SELECT COUNT(*) FROM notifications WHERE ownerId = :owner AND unread = 1")
    fun observeUnreadCount(owner: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE ownerId = :owner AND unread = 1 AND kind = :kind AND title = :title")
    suspend fun countUnread(owner: String, kind: NotificationKind, title: String): Int

    @Query("UPDATE notifications SET unread = 0 WHERE ownerId = :owner AND id = :id")
    suspend fun markRead(owner: String, id: Long)

    @Query("UPDATE notifications SET unread = 0 WHERE ownerId = :owner")
    suspend fun markAllRead(owner: String)

    @Query("DELETE FROM notifications WHERE ownerId = :owner")
    suspend fun clear(owner: String)

    /** Same rows as [clear]; the name rcx-nav's clearAll() calls. */
    @Query("DELETE FROM notifications WHERE ownerId = :ownerId")
    suspend fun deleteAllFor(ownerId: String)

    /** Deletes only the given ids that belong to [ownerId]; other owners' rows are never touched. */
    @Query("DELETE FROM notifications WHERE ownerId = :ownerId AND id IN (:ids)")
    suspend fun deleteByIdsFor(ownerId: String, ids: List<Long>)
}
