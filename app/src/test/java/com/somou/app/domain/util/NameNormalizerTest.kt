package com.somou.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NameNormalizerTest {

    @Test
    fun `blank and null names return null group key`() {
        assertNull(NameNormalizer.toGroupKey(null))
        assertNull(NameNormalizer.toGroupKey(""))
        assertNull(NameNormalizer.toGroupKey("   "))
        assertNull(NameNormalizer.cleanDisplayName("   "))
    }

    @Test
    fun `case accents spaces and simple plural share same group key`() {
        val base = NameNormalizer.toGroupKey("Frango")
        assertEquals(base, NameNormalizer.toGroupKey("frango"))
        assertEquals(base, NameNormalizer.toGroupKey("FRANGOS"))
        assertEquals(base, NameNormalizer.toGroupKey("  frangos  "))
        assertEquals(base, NameNormalizer.toGroupKey("frângo"))
    }

    @Test
    fun `brazilian portuguese grocery plurals normalize consistently`() {
        assertEquals(NameNormalizer.toGroupKey("Pão"), NameNormalizer.toGroupKey("pães"))
        assertEquals(NameNormalizer.toGroupKey("Limão"), NameNormalizer.toGroupKey("limões"))
        assertEquals(NameNormalizer.toGroupKey("Grão"), NameNormalizer.toGroupKey("grãos"))
        assertEquals(NameNormalizer.toGroupKey("Maçã"), NameNormalizer.toGroupKey("macas"))
        assertEquals(NameNormalizer.toGroupKey("Pastel"), NameNormalizer.toGroupKey("pastéis"))
    }

    @Test
    fun `invariable words ending in s are preserved`() {
        assertEquals("lapis", NameNormalizer.toGroupKey("Lápis"))
        assertEquals("gas", NameNormalizer.toGroupKey("Gás"))
        assertEquals("arroz", NameNormalizer.toGroupKey("Arroz"))
    }

    @Test
    fun `distinct names like Frango 1 do not merge with Frango`() {
        val keyA = NameNormalizer.toGroupKey("Frango")
        val keyB = NameNormalizer.toGroupKey("Frango 1")
        assertTrue(keyA != keyB)
    }

    @Test
    fun `suggestSimilar proposes Frango when typing Frango 1 without auto merging`() {
        val suggestions = NameNormalizer.suggestSimilar(
            query = "Frango 1",
            existingNames = listOf("Frango", "Biscoito", "Leite")
        )
        assertEquals(listOf("Frango"), suggestions)
    }

    @Test
    fun `suggestSimilar excludes exact normalized match`() {
        val suggestions = NameNormalizer.suggestSimilar(
            query = "frangos",
            existingNames = listOf("Frango", "Biscoito")
        )
        assertTrue(suggestions.isEmpty())
    }
}
