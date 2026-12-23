package com.somou.app.domain.model

import androidx.compose.runtime.Immutable

enum class ThemeAppearance(val label: String) {
    LIGHT("Claro"),
    DARK("Escuro"),
    SYSTEM("Sistema")
}

/**
 * Curated set of 5 coherent Light + Dark palettes for Somou.
 * Every palette has a harmonious Light and Dark mode.
 */
enum class SomouPaletteId(
    val displayName: String,
    val subtitle: String
) {
    AZIMOV("Azimov", "Laranja vibrante do Gera Senha"),
    OBSIDIAN("Obsidian", "Violeta grafite do Gera Senha"),
    SALT_AND_PEPPER("Monocromático", "Preto, cinza e branco minimalista"),
    FEIRA_VERDE("Feira Verde", "Esmeralda fresco e confortável"),
    CHOCOLATE_TRUFFLE("Chocolate Truffle", "Expresso, caramelo e creme");

    companion object {
        val DEFAULT: SomouPaletteId = AZIMOV

        fun fromStorageName(name: String?): SomouPaletteId {
            if (name.isNullOrBlank()) return DEFAULT
            return entries.firstOrNull { it.name == name } ?: DEFAULT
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
