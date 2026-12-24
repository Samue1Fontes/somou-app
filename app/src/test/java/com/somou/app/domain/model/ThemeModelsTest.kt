package com.somou.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModelsTest {

    @Test
    fun `default preference starts in light mode with ASIIMOV palette`() {
        val pref = ThemePreference()
        assertEquals(ThemeAppearance.LIGHT, pref.appearance)
        assertEquals(SomouPaletteId.ASIIMOV, pref.selectedPalette)
        assertEquals("ASIIMOV", pref.selectedPalette.displayName)
    }

    @Test
    fun `legacy stored palette names migrate safely to current five palettes`() {
        assertEquals(SomouPaletteId.ASIIMOV, SomouPaletteId.fromStorageName("AZIMOV"))
        assertEquals(SomouPaletteId.MONOCROMATICO, SomouPaletteId.fromStorageName("SALT_AND_PEPPER"))
        assertEquals(SomouPaletteId.INDUSTRIAL, SomouPaletteId.fromStorageName("CHOCOLATE_TRUFFLE"))
        assertEquals(SomouPaletteId.ESMERALDA, SomouPaletteId.fromStorageName("FEIRA_VERDE"))
        assertEquals(SomouPaletteId.OBSIDIAN, SomouPaletteId.fromStorageName("OBSIDIAN"))
        assertEquals(SomouPaletteId.ASIIMOV, SomouPaletteId.fromStorageName("REMOVED_THEME"))
        assertEquals(5, SomouPaletteId.entries.size)
    }
}
