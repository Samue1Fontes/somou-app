package com.somou.app.data.repository

import com.somou.app.data.local.dao.ShoppingDao
import com.somou.app.data.local.entity.CartItemEntity
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.GroupPreference
import com.somou.app.domain.model.ShoppingTrip
import com.somou.app.domain.model.TripSummary
import com.somou.app.domain.repository.ShoppingRepository
import com.somou.app.domain.util.NameNormalizer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomShoppingRepository @Inject constructor(
    private val dao: ShoppingDao
) : ShoppingRepository {

    override fun observeActiveTrip(): Flow<ShoppingTrip?> =
        dao.observeActiveTrip().map { it?.toDomain() }

    override fun observeItemsForTrip(tripId: Long): Flow<List<CartItem>> =
        dao.observeItemsForTrip(tripId).map { list -> list.map { it.toDomain() } }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeActiveItems(): Flow<List<CartItem>> =
        dao.observeActiveTrip().flatMapLatest { trip ->
            if (trip == null) {
                flowOf(emptyList())
            } else {
                dao.observeItemsForTrip(trip.id).map { list -> list.map { it.toDomain() } }
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeActiveGroupPreferences(): Flow<Map<String, GroupPreference>> =
        dao.observeActiveTrip().flatMapLatest { trip ->
            if (trip == null) {
                flowOf(emptyMap())
            } else {
                observeGroupPreferencesForTrip(trip.id)
            }
        }

    override fun observeGroupPreferencesForTrip(tripId: Long): Flow<Map<String, GroupPreference>> =
        dao.observeGroupPreferences(tripId).map { rows ->
            rows.associate { it.groupKey to it.toDomain() }
        }

    override fun observeHistory(): Flow<List<TripSummary>> =
        dao.observeClosedTripSummaries().map { rows ->
            rows.map { row ->
                TripSummary(
                    id = row.id,
                    startedAt = row.startedAt,
                    closedAt = row.closedAt,
                    totalCents = row.totalCents,
                    itemCount = row.itemCount,
                    totalUnits = row.totalUnits
                )
            }
        }

    override suspend fun ensureActiveTrip(): ShoppingTrip =
        dao.ensureActiveTrip(System.currentTimeMillis()).toDomain()

    override suspend fun addItem(unitPriceCents: Long, quantity: Int, rawName: String?): CartItem {
        require(unitPriceCents > 0L) { "Price must be greater than zero." }
        val safeQty = quantity.coerceAtLeast(1)
        val now = System.currentTimeMillis()
        val trip = dao.ensureActiveTrip(now)
        val cleanedName = NameNormalizer.cleanDisplayName(rawName)
        val groupKey = NameNormalizer.toGroupKey(cleanedName)

        val entity = CartItemEntity(
            tripId = trip.id,
            rawName = cleanedName,
            groupKey = groupKey,
            unitPriceCents = unitPriceCents,
            quantity = safeQty,
            createdAt = now
        )
        val id = dao.insertItem(entity)
        return entity.copy(id = id).toDomain()
    }

    override suspend fun restoreItem(item: CartItem) {
        dao.insertItem(CartItemEntity.fromDomain(item))
    }

    override suspend fun restoreItems(items: List<CartItem>) {
        if (items.isEmpty()) return
        dao.insertItems(items.map(CartItemEntity::fromDomain))
    }

    override suspend fun updateItem(
        itemId: Long,
        unitPriceCents: Long,
        quantity: Int,
        rawName: String?
    ): CartItem? {
        require(unitPriceCents > 0L) { "Price must be greater than zero." }
        val existing = dao.getItemById(itemId) ?: return null
        val cleanedName = NameNormalizer.cleanDisplayName(rawName)
        val groupKey = NameNormalizer.toGroupKey(cleanedName)
        val updated = existing.copy(
            rawName = cleanedName,
            groupKey = groupKey,
            unitPriceCents = unitPriceCents,
            quantity = quantity.coerceAtLeast(1)
        )
        dao.updateItem(updated)
        return existing.toDomain()
    }

    override suspend fun renameGroup(oldGroupKey: String, newRawName: String?): List<CartItem> {
        val activeTrip = dao.getActiveTrip() ?: return emptyList()
        val previous = dao.getItemsByGroupKey(activeTrip.id, oldGroupKey).map { it.toDomain() }
        if (previous.isEmpty()) return emptyList()

        val cleanedName = NameNormalizer.cleanDisplayName(newRawName)
        val newGroupKey = NameNormalizer.toGroupKey(cleanedName)
        dao.renameGroupWithPreferences(
            tripId = activeTrip.id,
            oldGroupKey = oldGroupKey,
            newRawName = cleanedName,
            newGroupKey = newGroupKey
        )
        return previous
    }

    override suspend fun deleteItem(itemId: Long): CartItem? {
        val existing = dao.getItemById(itemId) ?: return null
        dao.deleteItemById(itemId)
        return existing.toDomain()
    }

    override suspend fun deleteGroup(groupKey: String): List<CartItem> {
        val activeTrip = dao.getActiveTrip() ?: return emptyList()
        val items = dao.getItemsByGroupKey(activeTrip.id, groupKey).map { it.toDomain() }
        if (items.isNotEmpty()) {
            dao.deleteGroup(activeTrip.id, groupKey)
        }
        return items
    }

    override suspend fun clearActiveCart(): List<CartItem> {
        val activeTrip = dao.getActiveTrip() ?: return emptyList()
        val items = dao.getItemsForTrip(activeTrip.id).map { it.toDomain() }
        if (items.isNotEmpty()) {
            dao.deleteAllItemsInTrip(activeTrip.id)
            dao.deleteAllGroupPreferencesInTrip(activeTrip.id)
        }
        return items
    }

    override suspend fun setGroupFixedPrice(groupKey: String, isFixedPrice: Boolean) {
        val activeTrip = dao.ensureActiveTrip(System.currentTimeMillis())
        dao.setGroupFixedPrice(activeTrip.id, groupKey, isFixedPrice)
    }

    override suspend fun saveGroupOrder(orderedGroupPrefKeys: List<String>) {
        if (orderedGroupPrefKeys.isEmpty()) return
        val activeTrip = dao.getActiveTrip() ?: return
        dao.saveGroupOrder(activeTrip.id, orderedGroupPrefKeys)
    }

    override suspend fun startNewTrip(): Pair<Long?, Long> =
        dao.archiveAndStartNewTrip(System.currentTimeMillis())

    override suspend fun undoStartNewTrip(archivedTripId: Long, newTripId: Long) {
        dao.undoArchiveAndStartNewTrip(archivedTripId, newTripId)
    }

    override suspend fun deleteTripFromHistory(tripId: Long) {
        dao.deleteTripById(tripId)
    }
}
