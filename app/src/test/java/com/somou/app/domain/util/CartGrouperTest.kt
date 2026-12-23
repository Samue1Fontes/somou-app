package com.somou.app.domain.util

import com.somou.app.domain.model.CartItem
import com.somou.app.domain.model.GroupPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartGrouperTest {

    @Test
    fun `spec example calculates exact subtotals, total and price modes`() {
        val items = listOf(
            CartItem(
                id = 1L,
                tripId = 1L,
                rawName = "Frango",
                groupKey = NameNormalizer.toGroupKey("Frango"),
                unitPriceCents = 1847L,
                quantity = 1,
                createdAt = 100L
            ),
            CartItem(
                id = 2L,
                tripId = 1L,
                rawName = "frangos",
                groupKey = NameNormalizer.toGroupKey("frangos"),
                unitPriceCents = 2132L,
                quantity = 1,
                createdAt = 200L
            ),
            CartItem(
                id = 3L,
                tripId = 1L,
                rawName = "Biscoito",
                groupKey = NameNormalizer.toGroupKey("Biscoito"),
                unitPriceCents = 349L,
                quantity = 5,
                createdAt = 300L
            ),
            CartItem(
                id = 4L,
                tripId = 1L,
                rawName = null,
                groupKey = null,
                unitPriceCents = 699L,
                quantity = 1,
                createdAt = 400L
            )
        )

        val groups = CartGrouper.groupItems(items)
        assertEquals(3, groups.size)

        val frango = groups.first { it.groupKey == "frango" }
        assertEquals("Frango", frango.displayName)
        assertEquals(2, frango.totalUnits)
        assertEquals(3979L, frango.subtotalCents)
        // Two different prices -> inferred variable price mode
        assertFalse(frango.isFixedPrice)

        val biscoito = groups.first { it.groupKey == "biscoito" }
        assertEquals(5, biscoito.totalUnits)
        assertEquals(1745L, biscoito.subtotalCents)
        // Single uniform price -> inferred fixed price mode (iFood stepper)
        assertTrue(biscoito.isFixedPrice)

        val semNome = groups.first { !it.isNamed }
        assertEquals(CartGrouper.UNNAMED_LABEL, semNome.displayName)
        assertEquals(699L, semNome.subtotalCents)

        val totalCents = groups.sumOf { it.subtotalCents }
        assertEquals(6423L, totalCents)

        val withoutFrango = groups.filter { it.groupKey != "frango" }.sumOf { it.subtotalCents }
        assertEquals(2444L, withoutFrango)
    }

    @Test
    fun `explicit fixed price preference and custom sort order are respected`() {
        val items = listOf(
            CartItem(1L, 1L, "Sabonete", "sabonete", 349L, 1, 100L),
            CartItem(2L, 1L, "Frango", "frango", 1847L, 1, 200L),
            CartItem(3L, 1L, "Frango", "frango", 2132L, 1, 300L)
        )

        val prefs = mapOf(
            "sabonete" to GroupPreference(groupKey = "sabonete", isFixedPrice = false, sortOrder = 0),
            "frango" to GroupPreference(groupKey = "frango", isFixedPrice = true, sortOrder = 1)
        )

        val groups = CartGrouper.groupItems(items, prefs)
        assertEquals(listOf("sabonete", "frango"), groups.map { it.groupKey })
        assertFalse(groups[0].isFixedPrice)
        assertTrue(groups[1].isFixedPrice)
    }

    @Test
    fun `unnamed items never merge with each other`() {
        val items = listOf(
            CartItem(1L, 1L, null, null, 500L, 1, 100L),
            CartItem(2L, 1L, null, null, 750L, 1, 200L)
        )
        val groups = CartGrouper.groupItems(items)
        assertEquals(2, groups.size)
        assertTrue(groups.all { !it.isNamed && it.items.size == 1 })
    }
}
