package com.somou.app.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class CartItem(
    val id: Long,
    val tripId: Long,
    val rawName: String?,
    val groupKey: String?,
    val unitPriceCents: Long,
    val quantity: Int,
    val createdAt: Long
) {
    val subtotalCents: Long
        get() = unitPriceCents * quantity

    val isNamed: Boolean
        get() = !groupKey.isNullOrBlank() && !rawName.isNullOrBlank()
}

@Immutable
data class GroupPreference(
    val groupKey: String,
    val isFixedPrice: Boolean? = null,
    val sortOrder: Int? = null
)

@Immutable
data class CartGroup(
    val id: String,
    val groupKey: String?,
    val displayName: String,
    val items: List<CartItem>,
    val subtotalCents: Long,
    val totalUnits: Int,
    val lastUpdatedAt: Long,
    val isFixedPrice: Boolean,
    val hasExplicitPriceMode: Boolean = false,
    val sortOrder: Int? = null
) {
    val isNamed: Boolean
        get() = groupKey != null

    /**
     * When fixed-price, the single representative price used by the quick iFood "+1 / -1" stepper.
     */
    val primaryUnitPriceCents: Long
        get() = items.lastOrNull()?.unitPriceCents ?: 0L

    /**
     * True when every entry in this group shares the same unit price.
     */
    val hasUniformPrice: Boolean
        get() = items.map { it.unitPriceCents }.distinct().size <= 1
}

@Immutable
data class ShoppingTrip(
    val id: Long,
    val startedAt: Long,
    val closedAt: Long?
) {
    val isActive: Boolean
        get() = closedAt == null
}

@Immutable
data class TripSummary(
    val id: Long,
    val startedAt: Long,
    val closedAt: Long,
    val totalCents: Long,
    val itemCount: Int,
    val totalUnits: Int
)

/**
 * Snapshot used to undo any mutation (add, edit, remove item, remove group, clear cart).
 */
sealed interface UndoAction {
    val message: String

    data class ItemAdded(
        val itemId: Long,
        override val message: String
    ) : UndoAction

    data class ItemEdited(
        val previousItem: CartItem,
        override val message: String
    ) : UndoAction

    data class ItemsRemoved(
        val removedItems: List<CartItem>,
        override val message: String
    ) : UndoAction

    data class GroupRenamed(
        val previousItems: List<CartItem>,
        override val message: String
    ) : UndoAction

    data class TripArchived(
        val archivedTripId: Long,
        val newTripId: Long,
        override val message: String
    ) : UndoAction
}
