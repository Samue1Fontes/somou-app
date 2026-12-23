package com.somou.app.domain.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val brLocale = Locale.forLanguageTag("pt-BR")

    private val currencyFormat: ThreadLocal<NumberFormat> = ThreadLocal.withInitial {
        NumberFormat.getCurrencyInstance(brLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    /**
     * Maximum amount allowed on the POS-style keypad (R$ 999.999,99).
     */
    const val MAX_PRICE_CENTS: Long = 99_999_999L

    fun formatCents(cents: Long): String {
        val formatter = currencyFormat.get() ?: NumberFormat.getCurrencyInstance(brLocale)
        return formatter.format(cents / 100.0)
    }

    /**
     * Formats cents without the currency symbol, e.g. "18,47".
     */
    fun formatCentsPlain(cents: Long): String {
        val abs = kotlin.math.abs(cents)
        val reais = abs / 100
        val centavos = abs % 100
        val formattedReais = String.format(brLocale, "%,d", reais)
        val prefix = if (cents < 0) "-" else ""
        return "$prefix$formattedReais,${centavos.toString().padStart(2, '0')}"
    }

    /**
     * Appends a single digit (0-9) using POS/card-machine cent-shift entry.
     * Example: 0 -> 1 (0,01) -> 18 (0,18) -> 184 (1,84) -> 1847 (18,47).
     */
    fun appendDigit(currentCents: Long, digit: Int): Long {
        if (digit !in 0..9) return currentCents
        if (currentCents == 0L && digit == 0) return 0L
        val next = currentCents * 10L + digit
        return if (next <= MAX_PRICE_CENTS) next else currentCents
    }

    /**
     * Appends "00" quickly for whole-real prices (e.g. 12 -> 1200 = R$ 12,00).
     */
    fun appendDoubleZero(currentCents: Long): Long {
        if (currentCents == 0L) return 0L
        val next = currentCents * 100L
        return if (next <= MAX_PRICE_CENTS) next else currentCents
    }

    /**
     * Removes the last typed digit (backspace).
     */
    fun removeLastDigit(currentCents: Long): Long = currentCents / 10L

    /**
     * Parses user-typed decimal text (e.g. "18,47", "18.47", "R$ 18,47", "20") into cents.
     * Returns null when empty or invalid.
     */
    fun parseToCents(input: String): Long? {
        val cleaned = input
            .replace("R$", "")
            .replace(" ", "")
            .trim()
        if (cleaned.isEmpty()) return null

        val normalized = when {
            cleaned.contains(',') && cleaned.contains('.') -> {
                val lastComma = cleaned.lastIndexOf(',')
                val lastDot = cleaned.lastIndexOf('.')
                if (lastComma > lastDot) {
                    cleaned.replace(".", "").replace(",", ".")
                } else {
                    cleaned.replace(",", "")
                }
            }
            cleaned.contains(',') -> cleaned.replace(",", ".")
            else -> cleaned
        }

        val parts = normalized.split('.')
        if (parts.size > 2) return null

        val reais = if (parts[0].isEmpty()) 0L else parts[0].toLongOrNull() ?: return null
        if (reais < 0L) return null

        val centavos = if (parts.size == 2) {
            val frac = parts[1]
            if (frac.isEmpty()) 0L
            else if (frac.any { !it.isDigit() }) return null
            else frac.take(2).padEnd(2, '0').toLong()
        } else {
            0L
        }

        val total = reais * 100L + centavos
        return if (total in 1L..MAX_PRICE_CENTS) total else null
    }
}
