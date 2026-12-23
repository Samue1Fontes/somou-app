package com.somou.app.domain.repository

import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.ShoppingTrip
import com.somou.app.domain.model.TripSummary
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    fun observeActiveTrip(): Flow<ShoppingTrip?>
    fun observeItemsForTrip(tripId: Long): Flow<List<CartItem>>
    fun observeActiveItems(): Flow<List<CartItem>>
    fun observeHistory(): Flow<List<TripSummary>>

    suspend fun ensureActiveTrip(): ShoppingTrip
    suspend fun addItem(unitPriceCents: Long, quantity: Int, rawName: String?): CartItem
    suspend fun restoreItem(item: CartItem)
    suspend fun restoreItems(items: List<CartItem>)
    suspend fun updateItem(itemId: Long, unitPriceCents: Long, quantity: Int, rawName: String?): CartItem?
    suspend fun renameGroup(oldGroupKey: String, newRawName: String?): List<CartItem>
    suspend fun deleteItem(itemId: Long): CartItem?
    suspend fun deleteGroup(groupKey: String): List<CartItem>
    suspend fun clearActiveCart(): List<CartItem>

    /**
     * Archives the current active trip into history if non-empty, and starts a fresh active trip.
     * Returns pair(archivedTripIdOrNull, newActiveTripId).
     */
    suspend fun startNewTrip(): Pair<Long?, Long>

    /**
     * Undoes a recent [startNewTrip] operation by deleting the empty new trip and reopening the archived one.
     */
    suspend fun undoStartNewTrip(archivedTripId: Long, newTripId: Long)

    suspend fun deleteTripFromHistory(tripId: Long)
}
