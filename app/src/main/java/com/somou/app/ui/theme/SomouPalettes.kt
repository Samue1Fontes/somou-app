package com.somou.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.somou.app.domain.model.SomouPaletteId

@Immutable
data class SomouColorTokens(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val secondaryAccent: Color,
    val keyBackground: Color,
    val keyContent: Color,
    val keyOperatorBackground: Color,
    val keyOperatorContent: Color,
    val danger: Color,
    val success: Color,
    val isDark: Boolean
)

@Immutable
data class SomouPalettePair(
    val id: SomouPaletteId,
    val light: SomouColorTokens,
    val dark: SomouColorTokens
) {
    fun resolve(isDark: Boolean): SomouColorTokens = if (isDark) dark else light
}

object SomouPalettes {

    // 1. ASIIMOV (Default — crisp white/black with vivid signature orange)
    val Asiimov = SomouPalettePair(
        id = SomouPaletteId.ASIIMOV,
        light = SomouColorTokens(
            background = Color(0xFFF7F7F9),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE6E6EC),
            textPrimary = Color(0xFF0E0E11),
            textSecondary = Color(0xFF60606B),
            accent = Color(0xFFFF5F00),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFFEEE3),
            onAccentSoft = Color(0xFFB33E00),
            secondaryAccent = Color(0xFF0E0E11),
            keyBackground = Color(0xFFF1F2F6),
            keyContent = Color(0xFF0E0E11),
            keyOperatorBackground = Color(0xFFE3E5EC),
            keyOperatorContent = Color(0xFF0E0E11),
            danger = Color(0xFFE11D48),
            success = Color(0xFF059669),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0C0D10),
            surface = Color(0xFF16171C),
            surfaceElevated = Color(0xFF1F2028),
            outline = Color(0xFF2D2F3A),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFA2A5B3),
            accent = Color(0xFFFF7A1A),
            onAccent = Color(0xFF120800),
            accentSoft = Color(0xFF3E1F08),
            onAccentSoft = Color(0xFFFFBD85),
            secondaryAccent = Color(0xFFFFFFFF),
            keyBackground = Color(0xFF20222A),
            keyContent = Color(0xFFFFFFFF),
            keyOperatorBackground = Color(0xFF2F323E),
            keyOperatorContent = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 2. Obsidian (Deep velvet charcoal + luminous electric purple)
    val Obsidian = SomouPalettePair(
        id = SomouPaletteId.OBSIDIAN,
        light = SomouColorTokens(
            background = Color(0xFFF8F7FC),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE4E0F2),
            textPrimary = Color(0xFF12101A),
            textSecondary = Color(0xFF5D5775),
            accent = Color(0xFF7C3AED),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF0E8FF),
            onAccentSoft = Color(0xFF5B21B6),
            secondaryAccent = Color(0xFF12101A),
            keyBackground = Color(0xFFF0EDF8),
            keyContent = Color(0xFF12101A),
            keyOperatorBackground = Color(0xFFE2DCF2),
            keyOperatorContent = Color(0xFF12101A),
            danger = Color(0xFFE11D48),
            success = Color(0xFF059669),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0C0B12),
            surface = Color(0xFF161420),
            surfaceElevated = Color(0xFF201D2E),
            outline = Color(0xFF302B45),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFB0ABC8),
            accent = Color(0xFFA855F7),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF341C52),
            onAccentSoft = Color(0xFFE9D5FF),
            secondaryAccent = Color(0xFFFFFFFF),
            keyBackground = Color(0xFF211E30),
            keyContent = Color(0xFFFFFFFF),
            keyOperatorBackground = Color(0xFF312D46),
            keyOperatorContent = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 3. Monocromático (Stark gallery white & true black — crisp, NOT muddy gray!)
    val Monocromatico = SomouPalettePair(
        id = SomouPaletteId.MONOCROMATICO,
        light = SomouColorTokens(
            background = Color(0xFFF5F5F5),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDCDC),
            textPrimary = Color(0xFF0A0A0A),
            textSecondary = Color(0xFF5A5A5A),
            accent = Color(0xFF0A0A0A),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFEBEBEB),
            onAccentSoft = Color(0xFF0A0A0A),
            secondaryAccent = Color(0xFF3D3D3D),
            keyBackground = Color(0xFFF0F0F0),
            keyContent = Color(0xFF0A0A0A),
            keyOperatorBackground = Color(0xFFE0E0E0),
            keyOperatorContent = Color(0xFF0A0A0A),
            danger = Color(0xFFDC2626),
            success = Color(0xFF16A34A),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF09090B),
            surface = Color(0xFF141417),
            surfaceElevated = Color(0xFF1E1E22),
            outline = Color(0xFF323238),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFC4C4CC),
            accent = Color(0xFFFFFFFF),
            onAccent = Color(0xFF09090B),
            accentSoft = Color(0xFF2C2C32),
            onAccentSoft = Color(0xFFFFFFFF),
            secondaryAccent = Color(0xFFE4E4E7),
            keyBackground = Color(0xFF202026),
            keyContent = Color(0xFFFFFFFF),
            keyOperatorBackground = Color(0xFF32323A),
            keyOperatorContent = Color(0xFFFFFFFF),
            danger = Color(0xFFFF6B6B),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    // 4. Industrial (Modern Braun / Teenage Engineering inspired — clean concrete + signal vermilion)
    val Industrial = SomouPalettePair(
        id = SomouPaletteId.INDUSTRIAL,
        light = SomouColorTokens(
            background = Color(0xFFF3F3EF),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDCD4),
            textPrimary = Color(0xFF171715),
            textSecondary = Color(0xFF5E5E58),
            accent = Color(0xFFD93829),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFBE6E4),
            onAccentSoft = Color(0xFF991B12),
            secondaryAccent = Color(0xFF171715),
            keyBackground = Color(0xFFECECE6),
            keyContent = Color(0xFF171715),
            keyOperatorBackground = Color(0xFFDDDBD2),
            keyOperatorContent = Color(0xFF171715),
            danger = Color(0xFFB91C1C),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF121314),
            surface = Color(0xFF1B1D1F),
            surfaceElevated = Color(0xFF24272A),
            outline = Color(0xFF34383C),
            textPrimary = Color(0xFFF6F6F2),
            textSecondary = Color(0xFFA8ADB3),
            accent = Color(0xFFFF5240),
            onAccent = Color(0xFF140402),
            accentSoft = Color(0xFF3F1D19),
            onAccentSoft = Color(0xFFFFB5AD),
            secondaryAccent = Color(0xFFF6F6F2),
            keyBackground = Color(0xFF232629),
            keyContent = Color(0xFFF6F6F2),
            keyOperatorBackground = Color(0xFF33373C),
            keyOperatorContent = Color(0xFFF6F6F2),
            danger = Color(0xFFFF6B6B),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    // 5. Esmeralda (Clean neutral fintech canvas + crisp emerald accent — never overly green!)
    val Esmeralda = SomouPalettePair(
        id = SomouPaletteId.ESMERALDA,
        light = SomouColorTokens(
            background = Color(0xFFF6F7F8),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE3E7EB),
            textPrimary = Color(0xFF11181C),
            textSecondary = Color(0xFF5C666E),
            accent = Color(0xFF059669),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE2F7EE),
            onAccentSoft = Color(0xFF046C4E),
            secondaryAccent = Color(0xFF11181C),
            keyBackground = Color(0xFFF0F2F4),
            keyContent = Color(0xFF11181C),
            keyOperatorBackground = Color(0xFFE2E6EA),
            keyOperatorContent = Color(0xFF11181C),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0E1012),
            surface = Color(0xFF171A1E),
            surfaceElevated = Color(0xFF20242A),
            outline = Color(0xFF2E343C),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF9EA7B3),
            accent = Color(0xFF10B981),
            onAccent = Color(0xFF021A12),
            accentSoft = Color(0xFF10382B),
            onAccentSoft = Color(0xFF86EFAC),
            secondaryAccent = Color(0xFFF8FAFC),
            keyBackground = Color(0xFF20242A),
            keyContent = Color(0xFFF8FAFC),
            keyOperatorBackground = Color(0xFF2F353E),
            keyOperatorContent = Color(0xFFF8FAFC),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    val all: List<SomouPalettePair> = listOf(
        Asiimov,
        Obsidian,
        Monocromatico,
        Industrial,
        Esmeralda
    )

    fun byId(id: SomouPaletteId): SomouPalettePair =
        all.firstOrNull { it.id == id } ?: Asiimov
}
