package com.somou.app.domain.util

import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem

object CartGrouper {
    const val UNNAMED_LABEL = "Sem nome"

    /**
     * Groups cart items following the Somou business rules:
     * - Items sharing the same normalized group key belong to the same group.
     * - Unnamed items never group with each other (each forms its own row).
     * - Groups are ordered by most recently updated first so the item just added is right at hand.
     */
    fun groupItems(items: List<CartItem>): List<CartGroup> {
        if (items.isEmpty()) return emptyList()

        val namedBuckets = linkedMapOf<String, MutableList<CartItem>>()
        val unnamedGroups = mutableListOf<CartGroup>()

        for (item in items) {
            val key = item.groupKey
            if (key.isNullOrBlank()) {
                unnamedGroups += CartGroup(
                    id = "unnamed_${item.id}",
                    groupKey = null,
                    displayName = UNNAMED_LABEL,
                    items = listOf(item),
                    subtotalCents = item.subtotalCents,
                    totalUnits = item.quantity,
                    lastUpdatedAt = item.createdAt
                )
            } else {
                namedBuckets.getOrPut(key) { mutableListOf() }.add(item)
            }
        }

        val namedGroups = namedBuckets.map { (key, groupItems) ->
            // Earliest non-blank display name preserves how the user first named the group.
            val sortedItems = groupItems.sortedBy { it.createdAt }
            val displayName = sortedItems.firstOrNull { !it.rawName.isNullOrBlank() }?.rawName ?: key
            CartGroup(
                id = "group_$key",
                groupKey = key,
                displayName = displayName,
                items = sortedItems,
                subtotalCents = sortedItems.sumOf { it.subtotalCents },
                totalUnits = sortedItems.sumOf { it.quantity },
                lastUpdatedAt = sortedItems.maxOf { it.createdAt }
            )
        }

        return (namedGroups + unnamedGroups)
            .sortedByDescending { it.lastUpdatedAt }
    }

    /**
     * Returns unique display names ordered by most recently used in the current trip.
     */
    fun recentGroupNames(groups: List<CartGroup>): List<String> =
        groups
            .filter { it.isNamed }
            .sortedByDescending { it.lastUpdatedAt }
            .map { it.displayName }

    /**
     * Builds a concise composition string for a group row, e.g.:
     * "R$ 18,47 + R$ 21,32" or "5 × R$ 3,49".
     */
    fun formatComposition(group: CartGroup): String {
        val items = group.items
        if (items.size == 1) {
            val single = items.first()
            return if (single.quantity > 1) {
                "${single.quantity} × ${CurrencyFormatter.formatCents(single.unitPriceCents)}"
            } else {
                CurrencyFormatter.formatCents(single.unitPriceCents)
            }
        }

        return items.joinToString(" + ") { item ->
            if (item.quantity > 1) {
                "${item.quantity} × ${CurrencyFormatter.formatCents(item.unitPriceCents)}"
            } else {
                CurrencyFormatter.formatCents(item.unitPriceCents)
            }
        }
    }
}
