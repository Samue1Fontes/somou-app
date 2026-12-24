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

    // 1. ASIIMOV (Default — balanced signature orange, calm & crisp)
    val Asiimov = SomouPalettePair(
        id = SomouPaletteId.ASIIMOV,
        light = SomouColorTokens(
            background = Color(0xFFF6F6F8),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE6E6EC),
            textPrimary = Color(0xFF111114),
            textSecondary = Color(0xFF63636E),
            accent = Color(0xFFEB5E0B),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFDF0E7),
            onAccentSoft = Color(0xFFA83E00),
            secondaryAccent = Color(0xFF111114),
            keyBackground = Color(0xFFF1F2F6),
            keyContent = Color(0xFF111114),
            keyOperatorBackground = Color(0xFFE4E6ED),
            keyOperatorContent = Color(0xFF111114),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0F8A5F),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0F1013),
            surface = Color(0xFF17181D),
            surfaceElevated = Color(0xFF1F2128),
            outline = Color(0xFF2D303A),
            textPrimary = Color(0xFFF4F4F6),
            textSecondary = Color(0xFFA1A4B2),
            accent = Color(0xFFE86C24),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF331E12),
            onAccentSoft = Color(0xFFF7BE98),
            secondaryAccent = Color(0xFFF4F4F6),
            keyBackground = Color(0xFF22242C),
            keyContent = Color(0xFFF4F4F6),
            keyOperatorBackground = Color(0xFF30333E),
            keyOperatorContent = Color(0xFFF4F4F6),
            danger = Color(0xFFF27474),
            success = Color(0xFF34C38F),
            isDark = true
        )
    )

    // 2. Obsidian (Velvet graphite + calm vivid purple)
    val Obsidian = SomouPalettePair(
        id = SomouPaletteId.OBSIDIAN,
        light = SomouColorTokens(
            background = Color(0xFFF7F6FB),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE4E0F0),
            textPrimary = Color(0xFF15131E),
            textSecondary = Color(0xFF605B75),
            accent = Color(0xFF6D28D9),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF1ECFD),
            onAccentSoft = Color(0xFF5120A6),
            secondaryAccent = Color(0xFF15131E),
            keyBackground = Color(0xFFF0EDF7),
            keyContent = Color(0xFF15131E),
            keyOperatorBackground = Color(0xFFE3DDF1),
            keyOperatorContent = Color(0xFF15131E),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0F8A5F),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0F0E14),
            surface = Color(0xFF171620),
            surfaceElevated = Color(0xFF211F2D),
            outline = Color(0xFF312E42),
            textPrimary = Color(0xFFF5F4F8),
            textSecondary = Color(0xFFABA7C2),
            accent = Color(0xFF8E63EB),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF2D2148),
            onAccentSoft = Color(0xFFDCCEFF),
            secondaryAccent = Color(0xFFF5F4F8),
            keyBackground = Color(0xFF232030),
            keyContent = Color(0xFFF5F4F8),
            keyOperatorBackground = Color(0xFF322E44),
            keyOperatorContent = Color(0xFFF5F4F8),
            danger = Color(0xFFF27474),
            success = Color(0xFF34C38F),
            isDark = true
        )
    )

    // 3. Monocromático (Crisp gallery white & high-contrast true black)
    val Monocromatico = SomouPalettePair(
        id = SomouPaletteId.MONOCROMATICO,
        light = SomouColorTokens(
            background = Color(0xFFF5F5F5),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDCDC),
            textPrimary = Color(0xFF0E0E10),
            textSecondary = Color(0xFF5E5E62),
            accent = Color(0xFF141416),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFEBEBEE),
            onAccentSoft = Color(0xFF141416),
            secondaryAccent = Color(0xFF3F3F46),
            keyBackground = Color(0xFFF0F0F2),
            keyContent = Color(0xFF0E0E10),
            keyOperatorBackground = Color(0xFFE2E2E6),
            keyOperatorContent = Color(0xFF0E0E10),
            danger = Color(0xFFDC2626),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0B0B0D),
            surface = Color(0xFF151518),
            surfaceElevated = Color(0xFF1E1E22),
            outline = Color(0xFF34343A),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFC8C8D0),
            accent = Color(0xFFF4F4F6),
            onAccent = Color(0xFF0B0B0D),
            accentSoft = Color(0xFF2D2D33),
            onAccentSoft = Color(0xFFFFFFFF),
            secondaryAccent = Color(0xFFE4E4E7),
            keyBackground = Color(0xFF222227),
            keyContent = Color(0xFFFFFFFF),
            keyOperatorBackground = Color(0xFF34343C),
            keyOperatorContent = Color(0xFFFFFFFF),
            danger = Color(0xFFF27474),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    // 4. Ardósia (Clean modern architectural slate + calm steel blue)
    val Industrial = SomouPalettePair(
        id = SomouPaletteId.INDUSTRIAL,
        light = SomouColorTokens(
            background = Color(0xFFF4F6F9),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFDDE3EB),
            textPrimary = Color(0xFF121A24),
            textSecondary = Color(0xFF566373),
            accent = Color(0xFF2563EB),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE8F0FE),
            onAccentSoft = Color(0xFF1D4ED8),
            secondaryAccent = Color(0xFF121A24),
            keyBackground = Color(0xFFEDF1F5),
            keyContent = Color(0xFF121A24),
            keyOperatorBackground = Color(0xFFDDE4EC),
            keyOperatorContent = Color(0xFF121A24),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0F8A5F),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0E1217),
            surface = Color(0xFF161C23),
            surfaceElevated = Color(0xFF1F2731),
            outline = Color(0xFF2E3A47),
            textPrimary = Color(0xFFF2F5F9),
            textSecondary = Color(0xFF9EAAB8),
            accent = Color(0xFF4B83E8),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF1E2D45),
            onAccentSoft = Color(0xFFBBD3FF),
            secondaryAccent = Color(0xFFF2F5F9),
            keyBackground = Color(0xFF202833),
            keyContent = Color(0xFFF2F5F9),
            keyOperatorBackground = Color(0xFF2F3A48),
            keyOperatorContent = Color(0xFFF2F5F9),
            danger = Color(0xFFF27474),
            success = Color(0xFF34C38F),
            isDark = true
        )
    )

    // 5. Esmeralda (Neutral fintech canvas + calm emerald accent)
    val Esmeralda = SomouPalettePair(
        id = SomouPaletteId.ESMERALDA,
        light = SomouColorTokens(
            background = Color(0xFFF5F7F6),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE1E6E4),
            textPrimary = Color(0xFF111917),
            textSecondary = Color(0xFF5A6763),
            accent = Color(0xFF0F8A5F),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE6F4EE),
            onAccentSoft = Color(0xFF0B6244),
            secondaryAccent = Color(0xFF111917),
            keyBackground = Color(0xFFEEF2F0),
            keyContent = Color(0xFF111917),
            keyOperatorBackground = Color(0xFFDFE6E3),
            keyOperatorContent = Color(0xFF111917),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0F8A5F),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0E1211),
            surface = Color(0xFF161B19),
            surfaceElevated = Color(0xFF1F2623),
            outline = Color(0xFF2E3834),
            textPrimary = Color(0xFFF3F7F5),
            textSecondary = Color(0xFF9EACA6),
            accent = Color(0xFF239E73),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF163329),
            onAccentSoft = Color(0xFFA2E2C9),
            secondaryAccent = Color(0xFFF3F7F5),
            keyBackground = Color(0xFF202825),
            keyContent = Color(0xFFF3F7F5),
            keyOperatorBackground = Color(0xFF2F3A36),
            keyOperatorContent = Color(0xFFF3F7F5),
            danger = Color(0xFFF27474),
            success = Color(0xFF34C38F),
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
