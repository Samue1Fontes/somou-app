package com.somou.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.somou.app.data.local.entity.CartItemEntity
import com.somou.app.data.local.entity.GroupPreferenceEntity
import com.somou.app.data.local.entity.ShoppingTripEntity
import com.somou.app.data.local.entity.TripSummaryRow
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {

    @Query("SELECT * FROM shopping_trips WHERE closed_at IS NULL ORDER BY started_at DESC LIMIT 1")
    fun observeActiveTrip(): Flow<ShoppingTripEntity?>

    @Query("SELECT * FROM shopping_trips WHERE closed_at IS NULL ORDER BY started_at DESC LIMIT 1")
    suspend fun getActiveTrip(): ShoppingTripEntity?

    @Insert
    suspend fun insertTrip(trip: ShoppingTripEntity): Long

    @Query("UPDATE shopping_trips SET closed_at = :closedAt WHERE id = :tripId")
    suspend fun closeTrip(tripId: Long, closedAt: Long)

    @Query("UPDATE shopping_trips SET closed_at = NULL WHERE id = :tripId")
    suspend fun reopenTrip(tripId: Long)

    @Query("DELETE FROM shopping_trips WHERE id = :tripId")
    suspend fun deleteTripById(tripId: Long)

    @Query("SELECT * FROM cart_items WHERE trip_id = :tripId ORDER BY created_at DESC")
    fun observeItemsForTrip(tripId: Long): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE trip_id = :tripId ORDER BY created_at DESC")
    suspend fun getItemsForTrip(tripId: Long): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE id = :itemId LIMIT 1")
    suspend fun getItemById(itemId: Long): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE trip_id = :tripId AND group_key = :groupKey ORDER BY created_at ASC")
    suspend fun getItemsByGroupKey(tripId: Long, groupKey: String): List<CartItemEntity>

    @Query("SELECT COUNT(*) FROM cart_items WHERE trip_id = :tripId")
    suspend fun countItemsInTrip(tripId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CartItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<CartItemEntity>)

    @Update
    suspend fun updateItem(item: CartItemEntity)

    @Query(
        """
        UPDATE cart_items
        SET raw_name = :newRawName, group_key = :newGroupKey
        WHERE trip_id = :tripId AND group_key = :oldGroupKey
        """
    )
    suspend fun renameGroup(
        tripId: Long,
        oldGroupKey: String,
        newRawName: String?,
        newGroupKey: String?
    )

    @Query("DELETE FROM cart_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    @Query("DELETE FROM cart_items WHERE trip_id = :tripId AND group_key = :groupKey")
    suspend fun deleteGroup(tripId: Long, groupKey: String)

    @Query("DELETE FROM cart_items WHERE trip_id = :tripId")
    suspend fun deleteAllItemsInTrip(tripId: Long)

    // Group preferences (fixed/variable price mode + drag-reordered sort order)
    @Query("SELECT * FROM group_preferences WHERE trip_id = :tripId")
    fun observeGroupPreferences(tripId: Long): Flow<List<GroupPreferenceEntity>>

    @Query("SELECT * FROM group_preferences WHERE trip_id = :tripId AND group_key = :groupKey LIMIT 1")
    suspend fun getGroupPreference(tripId: Long, groupKey: String): GroupPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroupPreference(pref: GroupPreferenceEntity)

    @Query("DELETE FROM group_preferences WHERE trip_id = :tripId")
    suspend fun deleteAllGroupPreferencesInTrip(tripId: Long)

    @Query("DELETE FROM group_preferences WHERE trip_id = :tripId AND group_key = :groupKey")
    suspend fun deleteGroupPreference(tripId: Long, groupKey: String)

    @Transaction
    suspend fun renameGroupWithPreferences(
        tripId: Long,
        oldGroupKey: String,
        newRawName: String?,
        newGroupKey: String?
    ) {
        val oldPref = getGroupPreference(tripId, oldGroupKey)
        renameGroup(tripId, oldGroupKey, newRawName, newGroupKey)
        if (oldPref != null) {
            deleteGroupPreference(tripId, oldGroupKey)
            if (newGroupKey != null) {
                val targetPref = getGroupPreference(tripId, newGroupKey)
                // Preserve target preference when merging into an existing group; otherwise migrate old preference.
                upsertGroupPreference(
                    GroupPreferenceEntity(
                        tripId = tripId,
                        groupKey = newGroupKey,
                        isFixedPrice = targetPref?.isFixedPrice ?: oldPref.isFixedPrice,
                        sortOrder = targetPref?.sortOrder ?: oldPref.sortOrder
                    )
                )
            }
        }
    }

    @Transaction
    suspend fun setGroupFixedPrice(tripId: Long, groupKey: String, isFixedPrice: Boolean) {
        val current = getGroupPreference(tripId, groupKey)
        upsertGroupPreference(
            GroupPreferenceEntity(
                tripId = tripId,
                groupKey = groupKey,
                isFixedPrice = isFixedPrice,
                sortOrder = current?.sortOrder
            )
        )
    }

    @Transaction
    suspend fun saveGroupOrder(tripId: Long, orderedGroupPrefKeys: List<String>) {
        orderedGroupPrefKeys.forEachIndexed { index, key ->
            val current = getGroupPreference(tripId, key)
            upsertGroupPreference(
                GroupPreferenceEntity(
                    tripId = tripId,
                    groupKey = key,
                    isFixedPrice = current?.isFixedPrice,
                    sortOrder = index
                )
            )
        }
    }

    @Query(
        """
        SELECT
            t.id AS id,
            t.started_at AS started_at,
            t.closed_at AS closed_at,
            COALESCE(SUM(i.unit_price_cents * i.quantity), 0) AS total_cents,
            COUNT(i.id) AS item_count,
            COALESCE(SUM(i.quantity), 0) AS total_units
        FROM shopping_trips t
        INNER JOIN cart_items i ON i.trip_id = t.id
        WHERE t.closed_at IS NOT NULL
        GROUP BY t.id
        ORDER BY t.closed_at DESC
        """
    )
    fun observeClosedTripSummaries(): Flow<List<TripSummaryRow>>

    @Transaction
    suspend fun ensureActiveTrip(now: Long): ShoppingTripEntity {
        val current = getActiveTrip()
        if (current != null) return current
        val id = insertTrip(ShoppingTripEntity(startedAt = now, closedAt = null))
        return ShoppingTripEntity(id = id, startedAt = now, closedAt = null)
    }

    @Transaction
    suspend fun archiveAndStartNewTrip(now: Long): Pair<Long?, Long> {
        val current = getActiveTrip()
        val archivedTripId: Long? = if (current != null) {
            val count = countItemsInTrip(current.id)
            if (count > 0) {
                closeTrip(current.id, now)
                current.id
            } else {
                deleteTripById(current.id)
                null
            }
        } else {
            null
        }
        val newId = insertTrip(ShoppingTripEntity(startedAt = now, closedAt = null))
        return archivedTripId to newId
    }

    @Transaction
    suspend fun undoArchiveAndStartNewTrip(archivedTripId: Long, newTripId: Long) {
        deleteTripById(newTripId)
        reopenTrip(archivedTripId)
    }
}
