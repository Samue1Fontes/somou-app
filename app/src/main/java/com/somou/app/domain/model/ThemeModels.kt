package com.somou.app.domain.model

import androidx.compose.runtime.Immutable

enum class ThemeAppearance(val label: String) {
    LIGHT("Claro"),
    DARK("Escuro"),
    SYSTEM("Sistema")
}

/**
 * Curated set of 5 high-contrast, modern Light + Dark palettes for Somou?.
 * Every palette pairs a clean neutral canvas with a distinct, vivid accent.
 */
enum class SomouPaletteId(
    val displayName: String,
    val subtitle: String
) {
    ASIIMOV("ASIIMOV", "Identidade padrão • laranja vibrante"),
    OBSIDIAN("Obsidian", "Grafite profundo • roxo elétrico"),
    MONOCROMATICO("Monocromático", "Alto contraste preto e branco"),
    INDUSTRIAL("Industrial", "Concreto clean • vermelho sinal"),
    ESMERALDA("Esmeralda", "Neutro fintech • verde vibrante");

    companion object {
        val DEFAULT: SomouPaletteId = ASIIMOV

        fun fromStorageName(name: String?): SomouPaletteId {
            if (name.isNullOrBlank()) return DEFAULT
            // Graceful migration for users who had older palette IDs saved in DataStore
            return when (name) {
                "AZIMOV" -> ASIIMOV
                "SALT_AND_PEPPER" -> MONOCROMATICO
                "CHOCOLATE_TRUFFLE" -> INDUSTRIAL
                "FEIRA_VERDE" -> ESMERALDA
                else -> entries.firstOrNull { it.name == name } ?: DEFAULT
            }
        }
    }
}

@Immutable
data class ThemePreference(
    val appearance: ThemeAppearance = ThemeAppearance.LIGHT,
    val selectedPalette: SomouPaletteId = SomouPaletteId.DEFAULT,
    val hapticsEnabled: Boolean = true
) {
    fun resolvePalette(): SomouPaletteId = selectedPalette
}
