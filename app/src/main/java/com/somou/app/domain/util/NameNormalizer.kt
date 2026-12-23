package com.somou.app.domain.util

import java.text.Normalizer
import java.util.Locale

object NameNormalizer {
    private val ptBrLocale = Locale.forLanguageTag("pt-BR")
    private val combiningMarks = Regex("\\p{Mn}+")
    private val multiSpaces = Regex("\\s+")

    /**
     * Common Portuguese grocery words that naturally end in 's' and should NOT be stripped.
     */
    private val invariableWordsEndingInS = setOf(
        "lapis",
        "gas",
        "mes",
        "tres",
        "dois",
        "anis",
        "pires",
        "cais",
        "atlas",
        "virus",
        "bonus",
        "onus",
        "tenis",
        "cosmos"
    )

    /**
     * Cleans display text without destroying casing: trims and collapses extra spaces.
     * Returns null if blank.
     */
    fun cleanDisplayName(raw: String?): String? {
        if (raw == null) return null
        val cleaned = raw.trim().replace(multiSpaces, " ")
        return cleaned.ifEmpty { null }
    }

    /**
     * Produces the grouping key for a product name:
     * - Trims & collapses repeated spaces
     * - Strips diacritics/accents ("Pão" -> "pao", "Maçã" -> "maca")
     * - Lowercases in pt-BR
     * - Applies safe Portuguese singularization ("frangos" -> "frango", "pães" -> "pao",
     *   "limões" -> "limao", "grãos" -> "grao", "pastéis" -> "pastel")
     *
     * Returns null for blank input (unnamed items must never group together).
     */
    fun toGroupKey(raw: String?): String? {
        val cleaned = cleanDisplayName(raw) ?: return null
        val lowered = cleaned.lowercase(ptBrLocale)
        val withoutAccents = Normalizer.normalize(lowered, Normalizer.Form.NFD)
            .replace(combiningMarks, "")

        val words = withoutAccents.split(' ')
        val normalizedWords = words.map(::singularizeToken)
        return normalizedWords.joinToString(" ").ifBlank { null }
    }

    private fun singularizeToken(token: String): String {
        if (token.length <= 3) return token
        if (token in invariableWordsEndingInS) return token
        if (token.endsWith("ss")) return token

        return when {
            token.endsWith("oes") && token.length > 4 -> token.dropLast(3) + "ao"
            token.endsWith("aes") && token.length >= 4 -> token.dropLast(3) + "ao"
            token.endsWith("aos") && token.length >= 4 -> token.dropLast(1)
            token.endsWith("eis") && token.length > 4 -> token.dropLast(3) + "el"
            token.endsWith("s") -> token.dropLast(1)
            else -> token
        }
    }

    /**
     * Returns existing group names that look similar to [query] so the app can suggest them
     * without ever auto-merging distinct names (e.g. typing "Frango 1" suggests "Frango").
     */
    fun suggestSimilar(
        query: String,
        existingNames: List<String>,
        maxSuggestions: Int = 4
    ): List<String> {
        val trimmed = cleanDisplayName(query) ?: return emptyList()
        val queryKey = toGroupKey(trimmed) ?: return emptyList()

        data class ScoredCandidate(val name: String, val score: Int)

        val seenKeys = mutableSetOf<String>()
        val candidates = mutableListOf<ScoredCandidate>()

        for (existing in existingNames) {
            val existingKey = toGroupKey(existing) ?: continue
            if (!seenKeys.add(existingKey)) continue
            // Skip exact normalized match — the user is already targeting this exact group.
            if (existingKey == queryKey) continue

            val score = when {
                existingKey.startsWith(queryKey) || queryKey.startsWith(existingKey) -> 1
                existingKey.contains(queryKey) || queryKey.contains(existingKey) -> 2
                else -> {
                    val dist = levenshtein(queryKey, existingKey)
                    val maxAllowed = when {
                        minOf(queryKey.length, existingKey.length) <= 4 -> 1
                        minOf(queryKey.length, existingKey.length) <= 8 -> 2
                        else -> 3
                    }
                    if (dist <= maxAllowed) 3 + dist else Int.MAX_VALUE
                }
            }

            if (score != Int.MAX_VALUE) {
                candidates += ScoredCandidate(existing, score)
            }
        }

        return candidates
            .sortedWith(compareBy<ScoredCandidate> { it.score }.thenBy { it.name.lowercase(ptBrLocale) })
            .take(maxSuggestions)
            .map { it.name }
    }

    internal fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)

        for (i in 1..a.length) {
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(
                    current[j - 1] + 1,
                    previous[j] + 1,
                    previous[j - 1] + cost
                )
            }
            val tmp = previous
            previous = current
            current = tmp
        }
        return previous[b.length]
    }
}
