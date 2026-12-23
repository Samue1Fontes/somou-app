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

    // 1. Azimov (Gera Senha orange — default theme)
    val Azimov = SomouPalettePair(
        id = SomouPaletteId.AZIMOV,
        light = SomouColorTokens(
            background = Color(0xFFF8F8FA),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE7E7ED),
            textPrimary = Color(0xFF141417),
            textSecondary = Color(0xFF666670),
            accent = Color(0xFFE85D04),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFFEFE5),
            onAccentSoft = Color(0xFF9A3400),
            secondaryAccent = Color(0xFF141417),
            keyBackground = Color(0xFFF1F1F5),
            keyContent = Color(0xFF141417),
            keyOperatorBackground = Color(0xFFE4E4EC),
            keyOperatorContent = Color(0xFF141417),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0E9F6E),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF111113),
            surface = Color(0xFF1A1A1E),
            surfaceElevated = Color(0xFF232329),
            outline = Color(0xFF2E2E36),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFF9F9FAA),
            accent = Color(0xFFF97316),
            onAccent = Color(0xFF1A0A00),
            accentSoft = Color(0xFF3A2010),
            onAccentSoft = Color(0xFFFFC194),
            secondaryAccent = Color(0xFFF5F5F7),
            keyBackground = Color(0xFF23232A),
            keyContent = Color(0xFFF5F5F7),
            keyOperatorBackground = Color(0xFF32323C),
            keyOperatorContent = Color(0xFFF5F5F7),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 2. Obsidian (Gera Senha violet)
    val Obsidian = SomouPalettePair(
        id = SomouPaletteId.OBSIDIAN,
        light = SomouColorTokens(
            background = Color(0xFFF7F6FB),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE2DEF0),
            textPrimary = Color(0xFF181622),
            textSecondary = Color(0xFF5F5B73),
            accent = Color(0xFF6D28D9),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFEDE7FD),
            onAccentSoft = Color(0xFF4C1D95),
            secondaryAccent = Color(0xFF181622),
            keyBackground = Color(0xFFEEEBF6),
            keyContent = Color(0xFF181622),
            keyOperatorBackground = Color(0xFFE0DAEE),
            keyOperatorContent = Color(0xFF181622),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0E9F6E),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF121216),
            surface = Color(0xFF1B1B21),
            surfaceElevated = Color(0xFF25252D),
            outline = Color(0xFF30303B),
            textPrimary = Color(0xFFF4F4F6),
            textSecondary = Color(0xFF9E9EA9),
            accent = Color(0xFF8B5CF6),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF2E224A),
            onAccentSoft = Color(0xFFDCCBFF),
            secondaryAccent = Color(0xFFF4F4F6),
            keyBackground = Color(0xFF25252E),
            keyContent = Color(0xFFF4F4F6),
            keyOperatorBackground = Color(0xFF353542),
            keyOperatorContent = Color(0xFFF4F4F6),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 3. Monocromático (Salt & Pepper)
    val SaltAndPepper = SomouPalettePair(
        id = SomouPaletteId.SALT_AND_PEPPER,
        light = SomouColorTokens(
            background = Color(0xFFF6F6F6),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFDCDCDC),
            textPrimary = Color(0xFF161616),
            textSecondary = Color(0xFF606060),
            accent = Color(0xFF1F1F1F),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE8E8E8),
            onAccentSoft = Color(0xFF161616),
            secondaryAccent = Color(0xFF525252),
            keyBackground = Color(0xFFEEEEEE),
            keyContent = Color(0xFF161616),
            keyOperatorBackground = Color(0xFFDFDFDF),
            keyOperatorContent = Color(0xFF161616),
            danger = Color(0xFFBE123C),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0E0E0E),
            surface = Color(0xFF181818),
            surfaceElevated = Color(0xFF222222),
            outline = Color(0xFF333333),
            textPrimary = Color(0xFFF5F5F5),
            textSecondary = Color(0xFFA8A8A8),
            accent = Color(0xFFF2F2F2),
            onAccent = Color(0xFF121212),
            accentSoft = Color(0xFF303030),
            onAccentSoft = Color(0xFFF5F5F5),
            secondaryAccent = Color(0xFFB8B8B8),
            keyBackground = Color(0xFF242424),
            keyContent = Color(0xFFF5F5F5),
            keyOperatorBackground = Color(0xFF383838),
            keyOperatorContent = Color(0xFFF5F5F5),
            danger = Color(0xFFFB7185),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    // 4. Feira Verde (Fresh Market / Fintech emerald)
    val FeiraVerde = SomouPalettePair(
        id = SomouPaletteId.FEIRA_VERDE,
        light = SomouColorTokens(
            background = Color(0xFFF3F8F5),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFCDE1D4),
            textPrimary = Color(0xFF0F291A),
            textSecondary = Color(0xFF466854),
            accent = Color(0xFF15803D),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD5F1DE),
            onAccentSoft = Color(0xFF0E4F27),
            secondaryAccent = Color(0xFF166534),
            keyBackground = Color(0xFFE6F1EA),
            keyContent = Color(0xFF0F291A),
            keyOperatorBackground = Color(0xFFD2E4D9),
            keyOperatorContent = Color(0xFF0F291A),
            danger = Color(0xFFDC2626),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0D1611),
            surface = Color(0xFF15231B),
            surfaceElevated = Color(0xFF1E3126),
            outline = Color(0xFF2C4736),
            textPrimary = Color(0xFFECF8F0),
            textSecondary = Color(0xFF97BCA1),
            accent = Color(0xFF34D399),
            onAccent = Color(0xFF042618),
            accentSoft = Color(0xFF163D2C),
            onAccentSoft = Color(0xFFA7F3D0),
            secondaryAccent = Color(0xFF6EE7B7),
            keyBackground = Color(0xFF1C2E23),
            keyContent = Color(0xFFECF8F0),
            keyOperatorBackground = Color(0xFF294333),
            keyOperatorContent = Color(0xFFECF8F0),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 5. Chocolate Truffle (#713600, #C05800, #FDFBD4, #38240D)
    val ChocolateTruffle = SomouPalettePair(
        id = SomouPaletteId.CHOCOLATE_TRUFFLE,
        light = SomouColorTokens(
            background = Color(0xFFF9F6E8),
            surface = Color(0xFFFFFEF7),
            surfaceElevated = Color(0xFFFFFEF9),
            outline = Color(0xFFE2D7B4),
            textPrimary = Color(0xFF38240D),
            textSecondary = Color(0xFF71502B),
            accent = Color(0xFFC05800),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF8E1C8),
            onAccentSoft = Color(0xFF713600),
            secondaryAccent = Color(0xFF713600),
            keyBackground = Color(0xFFEEE6C8),
            keyContent = Color(0xFF38240D),
            keyOperatorBackground = Color(0xFFDFD2AA),
            keyOperatorContent = Color(0xFF38240D),
            danger = Color(0xFFB42318),
            success = Color(0xFF1E6F43),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF1B120A),
            surface = Color(0xFF261A0D),
            surfaceElevated = Color(0xFF332312),
            outline = Color(0xFF4B3318),
            textPrimary = Color(0xFFFDFBD4),
            textSecondary = Color(0xFFC9B491),
            accent = Color(0xFFE07A1F),
            onAccent = Color(0xFF1D1003),
            accentSoft = Color(0xFF4D2B0D),
            onAccentSoft = Color(0xFFFDD7AE),
            secondaryAccent = Color(0xFFDFAA6C),
            keyBackground = Color(0xFF332312),
            keyContent = Color(0xFFFDFBD4),
            keyOperatorBackground = Color(0xFF483118),
            keyOperatorContent = Color(0xFFFDFBD4),
            danger = Color(0xFFF87171),
            success = Color(0xFF52C48A),
            isDark = true
        )
    )

    val all: List<SomouPalettePair> = listOf(
        Azimov,
        Obsidian,
        SaltAndPepper,
        FeiraVerde,
        ChocolateTruffle
    )

    fun byId(id: SomouPaletteId): SomouPalettePair =
        all.firstOrNull { it.id == id } ?: Azimov
}
