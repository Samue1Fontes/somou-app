package com.somou.app.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun `pos cent shift builds price digit by digit`() {
        var cents = 0L
        cents = CurrencyFormatter.appendDigit(cents, 1)
        assertEquals(1L, cents)
        cents = CurrencyFormatter.appendDigit(cents, 8)
        assertEquals(18L, cents)
        cents = CurrencyFormatter.appendDigit(cents, 4)
        assertEquals(184L, cents)
        cents = CurrencyFormatter.appendDigit(cents, 7)
        assertEquals(1847L, cents)
        assertEquals("18,47", CurrencyFormatter.formatCentsPlain(cents))
    }

    @Test
    fun `double zero appends two zeros quickly`() {
        assertEquals(0L, CurrencyFormatter.appendDoubleZero(0L))
        assertEquals(1200L, CurrencyFormatter.appendDoubleZero(12L))
        assertEquals("12,00", CurrencyFormatter.formatCentsPlain(1200L))
    }

    @Test
    fun `backspace removes last digit`() {
        assertEquals(184L, CurrencyFormatter.removeLastDigit(1847L))
        assertEquals(0L, CurrencyFormatter.removeLastDigit(5L))
        assertEquals(0L, CurrencyFormatter.removeLastDigit(0L))
    }

    @Test
    fun `parseToCents handles brazilian and dotted inputs`() {
        assertEquals(1847L, CurrencyFormatter.parseToCents("18,47"))
        assertEquals(1847L, CurrencyFormatter.parseToCents("18.47"))
        assertEquals(1847L, CurrencyFormatter.parseToCents("R$ 18,47"))
        assertEquals(123456L, CurrencyFormatter.parseToCents("1.234,56"))
        assertEquals(2000L, CurrencyFormatter.parseToCents("20"))
        assertNull(CurrencyFormatter.parseToCents("0"))
        assertNull(CurrencyFormatter.parseToCents("0,00"))
        assertNull(CurrencyFormatter.parseToCents(""))
    }

    @Test
    fun `integer cents arithmetic avoids floating point drift`() {
        val total = 1847L + 2132L + (5L * 349L) + 699L
        assertEquals(6423L, total)
        assertEquals("64,23", CurrencyFormatter.formatCentsPlain(total))
    }
}
