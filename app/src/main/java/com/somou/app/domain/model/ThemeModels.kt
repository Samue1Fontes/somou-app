package com.somou.app.domain.model

import androidx.compose.runtime.Immutable

enum class ThemeAppearance(val label: String) {
    LIGHT("Claro"),
    DARK("Escuro"),
    SYSTEM("Sistema")
}

/**
 * Curated set of 5 calm, high-contrast Light + Dark palettes for Somou?.
 * Every palette pairs a clean neutral canvas with a refined, non-glaring accent.
 */
enum class SomouPaletteId(
    val displayName: String,
    val subtitle: String
) {
    ASIIMOV("ASIIMOV", "Padrão • laranja equilibrado"),
    OBSIDIAN("Obsidian", "Grafite • roxo suave"),
    MONOCROMATICO("Monocromático", "Contraste preto e branco"),
    INDUSTRIAL("Ardósia", "Cinza arquitetural • azul aço"),
    ESMERALDA("Esmeralda", "Neutro • verde confortável");

    companion object {
        val DEFAULT: SomouPaletteId = ASIIMOV

        fun fromStorageName(name: String?): SomouPaletteId {
            if (name.isNullOrBlank()) return DEFAULT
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
