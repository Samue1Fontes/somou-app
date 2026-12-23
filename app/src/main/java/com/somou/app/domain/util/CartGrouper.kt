package com.somou.app.domain.util

import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.GroupPreference

object CartGrouper {
    const val UNNAMED_LABEL = "Sem nome"

    /**
     * Groups cart items following Somou business rules:
     * - Items sharing the same normalized group key belong to the same group.
     * - Unnamed items never group with each other (each forms its own row).
     * - Explicit [preferences] control fixed-vs-variable price mode and drag-reordered [sortOrder].
     * - Without explicit price mode, a group is fixed-price when all its entries share the same unit price.
     */
    fun groupItems(
        items: List<CartItem>,
        preferences: Map<String, GroupPreference> = emptyMap()
    ): List<CartGroup> {
        if (items.isEmpty()) return emptyList()

        val namedBuckets = linkedMapOf<String, MutableList<CartItem>>()
        val unnamedGroups = mutableListOf<CartGroup>()

        for (item in items) {
            val key = item.groupKey
            if (key.isNullOrBlank()) {
                val prefKey = unnamedPrefKey(item.id)
                val pref = preferences[prefKey]
                unnamedGroups += CartGroup(
                    id = prefKey,
                    groupKey = null,
                    displayName = UNNAMED_LABEL,
                    items = listOf(item),
                    subtotalCents = item.subtotalCents,
                    totalUnits = item.quantity,
                    lastUpdatedAt = item.createdAt,
                    isFixedPrice = pref?.isFixedPrice ?: true,
                    hasExplicitPriceMode = pref?.isFixedPrice != null,
                    sortOrder = pref?.sortOrder
                )
            } else {
                namedBuckets.getOrPut(key) { mutableListOf() }.add(item)
            }
        }

        val namedGroups = namedBuckets.map { (key, groupItems) ->
            val sortedItems = groupItems.sortedBy { it.createdAt }
            val displayName = sortedItems.firstOrNull { !it.rawName.isNullOrBlank() }?.rawName ?: key
            val pref = preferences[key]
            val uniformPrice = sortedItems.map { it.unitPriceCents }.distinct().size <= 1
            val isFixed = pref?.isFixedPrice ?: uniformPrice

            CartGroup(
                id = "group_$key",
                groupKey = key,
                displayName = displayName,
                items = sortedItems,
                subtotalCents = sortedItems.sumOf { it.subtotalCents },
                totalUnits = sortedItems.sumOf { it.quantity },
                lastUpdatedAt = sortedItems.maxOf { it.createdAt },
                isFixedPrice = isFixed,
                hasExplicitPriceMode = pref?.isFixedPrice != null,
                sortOrder = pref?.sortOrder
            )
        }

        return (namedGroups + unnamedGroups).sortedWith(
            compareBy<CartGroup> { it.sortOrder ?: Int.MIN_VALUE }
                .thenByDescending { it.lastUpdatedAt }
        )
    }

    /**
     * Key used in `group_preferences` for an unnamed single-item group so drag ordering works on it too.
     */
    fun unnamedPrefKey(itemId: Long): String = "unnamed_$itemId"

    /**
     * Storage key used in `group_preferences` for any [CartGroup].
     */
    fun prefKeyFor(group: CartGroup): String = group.groupKey ?: group.id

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
