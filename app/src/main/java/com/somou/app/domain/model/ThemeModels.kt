package com.somou.app.domain.model

import androidx.compose.runtime.Immutable

enum class ThemeAppearance(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Escuro")
}

/**
 * Curated set of 15 coherent Light + Dark palettes for Somou.
 *
 * When [isCustomSelected] is false, Light mode defaults to [AZIMOV] and
 * Dark mode defaults to [OBSIDIAN] (mirroring Gera Senha).
 * When the user picks any palette explicitly, that palette drives BOTH
 * its Light and Dark modes harmoniously.
 */
enum class SomouPaletteId(
    val displayName: String,
    val subtitle: String
) {
    AZIMOV("Azimov", "Laranja vibrante do Gera Senha"),
    OBSIDIAN("Obsidian", "Violeta grafite do Gera Senha"),
    CHOCOLATE_TRUFFLE("Chocolate Truffle", "Expresso, caramelo e creme"),
    SALT_AND_PEPPER("Salt & Pepper", "Monocromático limpo"),
    UNDER_THE_MOONLIGHT("Moonlight", "Azul-pervinca e índigo"),
    GOTHIC_NOIR("Gothic Noir", "Taupe sóbrio e carvão"),
    QUITE_CLEAR("Quite Clear", "Verde-floresta e vinho"),
    WINTER_CHILL("Winter Chill", "Verde-água nórdico"),
    FROZEN_LAKE("Frozen Lake", "Azul-ardósia e marinho"),
    INK_WASH("Ink Wash", "Marfim, carvão e ardósia"),
    CUPERTINO("Cupertino", "Inspirado na Calculadora iOS"),
    FEIRA_VERDE("Feira Verde", "Esmeralda fresco de mercado"),
    NORD("Nord", "Ardósia ártica escandinava"),
    TERRACOTTA("Terracotta", "Argila quente editorial"),
    ROSE_QUARTZ("Rose Quartz", "Ameixa e rosa equilibrados");

    companion object {
        val DEFAULT_LIGHT: SomouPaletteId = AZIMOV
        val DEFAULT_DARK: SomouPaletteId = OBSIDIAN

        fun fromStorageName(name: String?): SomouPaletteId? {
            if (name.isNullOrBlank()) return null
            return entries.firstOrNull { it.name == name }
        }
    }
}

@Immutable
data class ThemePreference(
    val appearance: ThemeAppearance = ThemeAppearance.SYSTEM,
    val selectedPalette: SomouPaletteId? = null,
    val hapticsEnabled: Boolean = true
) {
    fun resolvePalette(isDark: Boolean): SomouPaletteId {
        return selectedPalette ?: if (isDark) SomouPaletteId.DEFAULT_DARK else SomouPaletteId.DEFAULT_LIGHT
    }
}
