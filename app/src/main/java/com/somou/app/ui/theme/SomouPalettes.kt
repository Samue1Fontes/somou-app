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

    // 1. Azimov (Gera Senha default Light + coherent Dark)
    val Azimov = SomouPalettePair(
        id = SomouPaletteId.AZIMOV,
        light = SomouColorTokens(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF5F5F7),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE5E5EA),
            textPrimary = Color(0xFF111113),
            textSecondary = Color(0xFF63636A),
            accent = Color(0xFFE85D04),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFFEFE5),
            onAccentSoft = Color(0xFF9A3400),
            secondaryAccent = Color(0xFF111113),
            keyBackground = Color(0xFFF2F2F5),
            keyContent = Color(0xFF111113),
            keyOperatorBackground = Color(0xFFE5E5EC),
            keyOperatorContent = Color(0xFF111113),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0E9F6E),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF121214),
            surface = Color(0xFF1B1B1F),
            surfaceElevated = Color(0xFF242429),
            outline = Color(0xFF2E2E35),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFF9E9EA8),
            accent = Color(0xFFF97316),
            onAccent = Color(0xFF1A0A00),
            accentSoft = Color(0xFF3A2010),
            onAccentSoft = Color(0xFFFFBA8A),
            secondaryAccent = Color(0xFFF5F5F7),
            keyBackground = Color(0xFF232329),
            keyContent = Color(0xFFF5F5F7),
            keyOperatorBackground = Color(0xFF32323A),
            keyOperatorContent = Color(0xFFF5F5F7),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 2. Obsidian (Gera Senha default Dark + coherent Light)
    val Obsidian = SomouPalettePair(
        id = SomouPaletteId.OBSIDIAN,
        light = SomouColorTokens(
            background = Color(0xFFFAFAFC),
            surface = Color(0xFFF1EFF7),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE0DCEB),
            textPrimary = Color(0xFF181622),
            textSecondary = Color(0xFF5E5A70),
            accent = Color(0xFF6D28D9),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFECE6FC),
            onAccentSoft = Color(0xFF4C1D95),
            secondaryAccent = Color(0xFF181622),
            keyBackground = Color(0xFFEEEBF5),
            keyContent = Color(0xFF181622),
            keyOperatorBackground = Color(0xFFE1DCF0),
            keyOperatorContent = Color(0xFF181622),
            danger = Color(0xFFDC2626),
            success = Color(0xFF0E9F6E),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF141416),
            surface = Color(0xFF1E1E22),
            surfaceElevated = Color(0xFF26262C),
            outline = Color(0xFF2C2C32),
            textPrimary = Color(0xFFF4F4F5),
            textSecondary = Color(0xFF9A9AA3),
            accent = Color(0xFF8B5CF6),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFF2E224A),
            onAccentSoft = Color(0xFFD8C6FF),
            secondaryAccent = Color(0xFFF4F4F5),
            keyBackground = Color(0xFF25252B),
            keyContent = Color(0xFFF4F4F5),
            keyOperatorBackground = Color(0xFF34343D),
            keyOperatorContent = Color(0xFFF4F4F5),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 3. Chocolate Truffle (#713600, #C05800, #FDFBD4, #38240D)
    val ChocolateTruffle = SomouPalettePair(
        id = SomouPaletteId.CHOCOLATE_TRUFFLE,
        light = SomouColorTokens(
            background = Color(0xFFFDFBF0),
            surface = Color(0xFFF6F1D8),
            surfaceElevated = Color(0xFFFFFEF7),
            outline = Color(0xFFE2D7B4),
            textPrimary = Color(0xFF38240D),
            textSecondary = Color(0xFF71502B),
            accent = Color(0xFFC05800),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF8E1C8),
            onAccentSoft = Color(0xFF713600),
            secondaryAccent = Color(0xFF713600),
            keyBackground = Color(0xFFEDE5C6),
            keyContent = Color(0xFF38240D),
            keyOperatorBackground = Color(0xFFDFD2AA),
            keyOperatorContent = Color(0xFF38240D),
            danger = Color(0xFFB42318),
            success = Color(0xFF1E6F43),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF1D140B),
            surface = Color(0xFF291C0E),
            surfaceElevated = Color(0xFF352412),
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

    // 4. Salt & Pepper (#FFFFFF, #D4D4D4, #B3B3B3, #2B2B2B)
    val SaltAndPepper = SomouPalettePair(
        id = SomouPaletteId.SALT_AND_PEPPER,
        light = SomouColorTokens(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF2F2F2),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFD4D4D4),
            textPrimary = Color(0xFF1A1A1A),
            textSecondary = Color(0xFF5C5C5C),
            accent = Color(0xFF2B2B2B),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE5E5E5),
            onAccentSoft = Color(0xFF1A1A1A),
            secondaryAccent = Color(0xFF525252),
            keyBackground = Color(0xFFEFEFEF),
            keyContent = Color(0xFF1A1A1A),
            keyOperatorBackground = Color(0xFFDCDCDC),
            keyOperatorContent = Color(0xFF1A1A1A),
            danger = Color(0xFFBE123C),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF111111),
            surface = Color(0xFF1C1C1C),
            surfaceElevated = Color(0xFF262626),
            outline = Color(0xFF343434),
            textPrimary = Color(0xFFF5F5F5),
            textSecondary = Color(0xFFA8A8A8),
            accent = Color(0xFFF2F2F2),
            onAccent = Color(0xFF141414),
            accentSoft = Color(0xFF333333),
            onAccentSoft = Color(0xFFF5F5F5),
            secondaryAccent = Color(0xFFB3B3B3),
            keyBackground = Color(0xFF262626),
            keyContent = Color(0xFFF5F5F5),
            keyOperatorBackground = Color(0xFF3A3A3A),
            keyOperatorContent = Color(0xFFF5F5F5),
            danger = Color(0xFFFB7185),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    // 5. Under the Moonlight (#CCCCFF, #A3A3CC, #5C5C99, #292966)
    val UnderTheMoonlight = SomouPalettePair(
        id = SomouPaletteId.UNDER_THE_MOONLIGHT,
        light = SomouColorTokens(
            background = Color(0xFFF5F5FF),
            surface = Color(0xFFEAEAFA),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFCBCBE6),
            textPrimary = Color(0xFF222255),
            textSecondary = Color(0xFF535385),
            accent = Color(0xFF3D3D85),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFDCDCFF),
            onAccentSoft = Color(0xFF292966),
            secondaryAccent = Color(0xFF5C5C99),
            keyBackground = Color(0xFFE3E3F7),
            keyContent = Color(0xFF222255),
            keyOperatorBackground = Color(0xFFD0D0EC),
            keyOperatorContent = Color(0xFF222255),
            danger = Color(0xFFC81E4C),
            success = Color(0xFF157A57),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF141432),
            surface = Color(0xFF1E1E46),
            surfaceElevated = Color(0xFF29295B),
            outline = Color(0xFF3A3A73),
            textPrimary = Color(0xFFEEEEFE),
            textSecondary = Color(0xFFAFAFD8),
            accent = Color(0xFFB5B5FF),
            onAccent = Color(0xFF1B1B4B),
            accentSoft = Color(0xFF343470),
            onAccentSoft = Color(0xFFE0E0FF),
            secondaryAccent = Color(0xFF9E9ED4),
            keyBackground = Color(0xFF282857),
            keyContent = Color(0xFFEEEEFE),
            keyOperatorBackground = Color(0xFF393973),
            keyOperatorContent = Color(0xFFEEEEFE),
            danger = Color(0xFFFDA4AF),
            success = Color(0xFF6EE7B7),
            isDark = true
        )
    )

    // 6. Gothic Noir (#000000, #D1D0D0, #988686, #5C4E4E)
    val GothicNoir = SomouPalettePair(
        id = SomouPaletteId.GOTHIC_NOIR,
        light = SomouColorTokens(
            background = Color(0xFFEFECEB),
            surface = Color(0xFFE4E0DF),
            surfaceElevated = Color(0xFFF9F7F7),
            outline = Color(0xFFCBBFBF),
            textPrimary = Color(0xFF1E1818),
            textSecondary = Color(0xFF5C4E4E),
            accent = Color(0xFF473A3A),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD8CECE),
            onAccentSoft = Color(0xFF2C2222),
            secondaryAccent = Color(0xFF7D6B6B),
            keyBackground = Color(0xFFDED9D8),
            keyContent = Color(0xFF1E1818),
            keyOperatorBackground = Color(0xFFCDC5C5),
            keyOperatorContent = Color(0xFF1E1818),
            danger = Color(0xFF9F1239),
            success = Color(0xFF166534),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0E0C0C),
            surface = Color(0xFF1C1818),
            surfaceElevated = Color(0xFF272121),
            outline = Color(0xFF3D3434),
            textPrimary = Color(0xFFEBE8E8),
            textSecondary = Color(0xFFB3A3A3),
            accent = Color(0xFFC8B4B4),
            onAccent = Color(0xFF1A1414),
            accentSoft = Color(0xFF3B3030),
            onAccentSoft = Color(0xFFEAE0E0),
            secondaryAccent = Color(0xFF988686),
            keyBackground = Color(0xFF262020),
            keyContent = Color(0xFFEBE8E8),
            keyOperatorBackground = Color(0xFF382F2F),
            keyOperatorContent = Color(0xFFEBE8E8),
            danger = Color(0xFFF48FB1),
            success = Color(0xFF66BB8A),
            isDark = true
        )
    )

    // 7. Quite Clear (#CBCBCB, #F2F2F2, #174D38, #4D1717)
    val QuiteClear = SomouPalettePair(
        id = SomouPaletteId.QUITE_CLEAR,
        light = SomouColorTokens(
            background = Color(0xFFF2F2F2),
            surface = Color(0xFFE5E6E5),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFCBCBCB),
            textPrimary = Color(0xFF16201B),
            textSecondary = Color(0xFF4F5954),
            accent = Color(0xFF174D38),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD2E5DC),
            onAccentSoft = Color(0xFF0E3828),
            secondaryAccent = Color(0xFF4D1717),
            keyBackground = Color(0xFFE3E4E3),
            keyContent = Color(0xFF16201B),
            keyOperatorBackground = Color(0xFFD2D4D2),
            keyOperatorContent = Color(0xFF16201B),
            danger = Color(0xFF7F1D1D),
            success = Color(0xFF174D38),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF101614),
            surface = Color(0xFF18221E),
            surfaceElevated = Color(0xFF212E29),
            outline = Color(0xFF2E3F38),
            textPrimary = Color(0xFFEDF2EF),
            textSecondary = Color(0xFF9EB0A6),
            accent = Color(0xFF4FB088),
            onAccent = Color(0xFF062317),
            accentSoft = Color(0xFF1B3F31),
            onAccentSoft = Color(0xFFB5EAD3),
            secondaryAccent = Color(0xFFD67A7A),
            keyBackground = Color(0xFF202B26),
            keyContent = Color(0xFFEDF2EF),
            keyOperatorBackground = Color(0xFF2E3D36),
            keyOperatorContent = Color(0xFFEDF2EF),
            danger = Color(0xFFE57373),
            success = Color(0xFF4FB088),
            isDark = true
        )
    )

    // 8. Winter Chill (#B8E3E9, #93B1B5, #4F7C82, #0B2E33)
    val WinterChill = SomouPalettePair(
        id = SomouPaletteId.WINTER_CHILL,
        light = SomouColorTokens(
            background = Color(0xFFF1F9FA),
            surface = Color(0xFFE1F1F3),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFB8D4D8),
            textPrimary = Color(0xFF0B2E33),
            textSecondary = Color(0xFF3E6166),
            accent = Color(0xFF0B4F58),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFB8E3E9),
            onAccentSoft = Color(0xFF0B2E33),
            secondaryAccent = Color(0xFF4F7C82),
            keyBackground = Color(0xFFD9ECF0),
            keyContent = Color(0xFF0B2E33),
            keyOperatorBackground = Color(0xFFC2DFE4),
            keyOperatorContent = Color(0xFF0B2E33),
            danger = Color(0xFFB42318),
            success = Color(0xFF0E7454),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0B1F23),
            surface = Color(0xFF122C31),
            surfaceElevated = Color(0xFF1B3A40),
            outline = Color(0xFF285058),
            textPrimary = Color(0xFFE8F7F9),
            textSecondary = Color(0xFF9EC2C7),
            accent = Color(0xFF7FD1DC),
            onAccent = Color(0xFF062529),
            accentSoft = Color(0xFF1A474F),
            onAccentSoft = Color(0xFFC5EEF3),
            secondaryAccent = Color(0xFF93B1B5),
            keyBackground = Color(0xFF18363C),
            keyContent = Color(0xFFE8F7F9),
            keyOperatorBackground = Color(0xFF244B52),
            keyOperatorContent = Color(0xFFE8F7F9),
            danger = Color(0xFFF87171),
            success = Color(0xFF5EEAD4),
            isDark = true
        )
    )

    // 9. Frozen Lake (#6D8196, #ADD8E6, #FFFAFA, #000080)
    val FrozenLake = SomouPalettePair(
        id = SomouPaletteId.FROZEN_LAKE,
        light = SomouColorTokens(
            background = Color(0xFFFAFBFD),
            surface = Color(0xFFECF2F7),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFC6D4E1),
            textPrimary = Color(0xFF10203A),
            textSecondary = Color(0xFF4C6076),
            accent = Color(0xFF0A2472),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD6E9F5),
            onAccentSoft = Color(0xFF0A2472),
            secondaryAccent = Color(0xFF6D8196),
            keyBackground = Color(0xFFE5EDF4),
            keyContent = Color(0xFF10203A),
            keyOperatorBackground = Color(0xFFCFDDE9),
            keyOperatorContent = Color(0xFF10203A),
            danger = Color(0xFFC81E1E),
            success = Color(0xFF0F766E),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0D1726),
            surface = Color(0xFF15243A),
            surfaceElevated = Color(0xFF1E324F),
            outline = Color(0xFF2D4669),
            textPrimary = Color(0xFFF0F6FC),
            textSecondary = Color(0xFF9CB2C9),
            accent = Color(0xFF8ECAE6),
            onAccent = Color(0xFF082036),
            accentSoft = Color(0xFF1F3E64),
            onAccentSoft = Color(0xFFD8F0FA),
            secondaryAccent = Color(0xFF7FA1C3),
            keyBackground = Color(0xFF1C2E47),
            keyContent = Color(0xFFF0F6FC),
            keyOperatorBackground = Color(0xFF2A4161),
            keyOperatorContent = Color(0xFFF0F6FC),
            danger = Color(0xFFF87171),
            success = Color(0xFF4FD1C5),
            isDark = true
        )
    )

    // 10. Ink Wash (#4A4A4A, #CBCBCB, #FFFFE3, #6D8196)
    val InkWash = SomouPalettePair(
        id = SomouPaletteId.INK_WASH,
        light = SomouColorTokens(
            background = Color(0xFFFCFCF0),
            surface = Color(0xFFF0F0E1),
            surfaceElevated = Color(0xFFFFFFF7),
            outline = Color(0xFFD3D3C4),
            textPrimary = Color(0xFF2E2E2E),
            textSecondary = Color(0xFF5F5F5A),
            accent = Color(0xFF4A6178),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFE0E6EC),
            onAccentSoft = Color(0xFF2C3E50),
            secondaryAccent = Color(0xFF4A4A4A),
            keyBackground = Color(0xFFE8E8D8),
            keyContent = Color(0xFF2E2E2E),
            keyOperatorBackground = Color(0xFFD6D6C6),
            keyOperatorContent = Color(0xFF2E2E2E),
            danger = Color(0xFFB42318),
            success = Color(0xFF2D6A4F),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF17191B),
            surface = Color(0xFF222528),
            surfaceElevated = Color(0xFF2C3034),
            outline = Color(0xFF3E444A),
            textPrimary = Color(0xFFF5F5DF),
            textSecondary = Color(0xFFB4B6AA),
            accent = Color(0xFF93ADC6),
            onAccent = Color(0xFF13202C),
            accentSoft = Color(0xFF2D3B48),
            onAccentSoft = Color(0xFFDCE7F2),
            secondaryAccent = Color(0xFFCBCBCB),
            keyBackground = Color(0xFF2A2E32),
            keyContent = Color(0xFFF5F5DF),
            keyOperatorBackground = Color(0xFF3A4046),
            keyOperatorContent = Color(0xFFF5F5DF),
            danger = Color(0xFFF87171),
            success = Color(0xFF74C69D),
            isDark = true
        )
    )

    // 11. Cupertino (iOS Calculator inspired — high contrast neutral + amber)
    val Cupertino = SomouPalettePair(
        id = SomouPaletteId.CUPERTINO,
        light = SomouColorTokens(
            background = Color(0xFFFBFBFD),
            surface = Color(0xFFF0F0F3),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE0E0E5),
            textPrimary = Color(0xFF000000),
            textSecondary = Color(0xFF636366),
            accent = Color(0xFFD97706),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFFEF3C7),
            onAccentSoft = Color(0xFF92400E),
            secondaryAccent = Color(0xFF3A3A3C),
            keyBackground = Color(0xFFEBEBEF),
            keyContent = Color(0xFF000000),
            keyOperatorBackground = Color(0xFFD6D6DC),
            keyOperatorContent = Color(0xFF000000),
            danger = Color(0xFFDC2626),
            success = Color(0xFF16A34A),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF000000),
            surface = Color(0xFF1C1C1E),
            surfaceElevated = Color(0xFF2C2C2E),
            outline = Color(0xFF3A3A3C),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFA1A1A6),
            accent = Color(0xFFFF9F0A),
            onAccent = Color(0xFF1A0F00),
            accentSoft = Color(0xFF3D2908),
            onAccentSoft = Color(0xFFFFD180),
            secondaryAccent = Color(0xFFA5A5A5),
            keyBackground = Color(0xFF2C2C2E),
            keyContent = Color(0xFFFFFFFF),
            keyOperatorBackground = Color(0xFF48484A),
            keyOperatorContent = Color(0xFFFFFFFF),
            danger = Color(0xFFFF453A),
            success = Color(0xFF30D158),
            isDark = true
        )
    )

    // 12. Feira Verde (Fresh Market / Fintech emerald)
    val FeiraVerde = SomouPalettePair(
        id = SomouPaletteId.FEIRA_VERDE,
        light = SomouColorTokens(
            background = Color(0xFFF6FBF8),
            surface = Color(0xFFE8F4ED),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFC4DFCE),
            textPrimary = Color(0xFF0F291A),
            textSecondary = Color(0xFF436451),
            accent = Color(0xFF15803D),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD1F2DC),
            onAccentSoft = Color(0xFF0E4F27),
            secondaryAccent = Color(0xFF166534),
            keyBackground = Color(0xFFE1EFE7),
            keyContent = Color(0xFF0F291A),
            keyOperatorBackground = Color(0xFFCCE3D5),
            keyOperatorContent = Color(0xFF0F291A),
            danger = Color(0xFFDC2626),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF0D1711),
            surface = Color(0xFF15241B),
            surfaceElevated = Color(0xFF1E3226),
            outline = Color(0xFF2B4635),
            textPrimary = Color(0xFFECF8F0),
            textSecondary = Color(0xFF96BA9F),
            accent = Color(0xFF34D399),
            onAccent = Color(0xFF042618),
            accentSoft = Color(0xFF163C2B),
            onAccentSoft = Color(0xFFA7F3D0),
            secondaryAccent = Color(0xFF6EE7B7),
            keyBackground = Color(0xFF1C2E23),
            keyContent = Color(0xFFECF8F0),
            keyOperatorBackground = Color(0xFF294232),
            keyOperatorContent = Color(0xFFECF8F0),
            danger = Color(0xFFF87171),
            success = Color(0xFF34D399),
            isDark = true
        )
    )

    // 13. Nord (Classic Scandinavian UX palette)
    val Nord = SomouPalettePair(
        id = SomouPaletteId.NORD,
        light = SomouColorTokens(
            background = Color(0xFFECEFF4),
            surface = Color(0xFFE5E9F0),
            surfaceElevated = Color(0xFFF8F9FB),
            outline = Color(0xFFD0D7E2),
            textPrimary = Color(0xFF2E3440),
            textSecondary = Color(0xFF4C566A),
            accent = Color(0xFF4C6F98),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFD8E4F0),
            onAccentSoft = Color(0xFF2E3440),
            secondaryAccent = Color(0xFF5E81AC),
            keyBackground = Color(0xFFDDE3EC),
            keyContent = Color(0xFF2E3440),
            keyOperatorBackground = Color(0xFFCBD4E1),
            keyOperatorContent = Color(0xFF2E3440),
            danger = Color(0xFFBF616A),
            success = Color(0xFF5D874B),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF242933),
            surface = Color(0xFF2E3440),
            surfaceElevated = Color(0xFF3B4252),
            outline = Color(0xFF434C5E),
            textPrimary = Color(0xFFECEFF4),
            textSecondary = Color(0xFFD0D7E2),
            accent = Color(0xFF88C0D0),
            onAccent = Color(0xFF1B2733),
            accentSoft = Color(0xFF35485C),
            onAccentSoft = Color(0xFFD8EEF5),
            secondaryAccent = Color(0xFF81A1C1),
            keyBackground = Color(0xFF3B4252),
            keyContent = Color(0xFFECEFF4),
            keyOperatorBackground = Color(0xFF4C566A),
            keyOperatorContent = Color(0xFFECEFF4),
            danger = Color(0xFFD57780),
            success = Color(0xFFA3BE8C),
            isDark = true
        )
    )

    // 14. Terracotta (Modern editorial warm clay)
    val Terracotta = SomouPalettePair(
        id = SomouPaletteId.TERRACOTTA,
        light = SomouColorTokens(
            background = Color(0xFFFDF8F4),
            surface = Color(0xFFF5EAE2),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE3CFC1),
            textPrimary = Color(0xFF331D15),
            textSecondary = Color(0xFF734D3F),
            accent = Color(0xFFB85042),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF6DCD6),
            onAccentSoft = Color(0xFF6E251C),
            secondaryAccent = Color(0xFF5E7A6A),
            keyBackground = Color(0xFFEDE0D6),
            keyContent = Color(0xFF331D15),
            keyOperatorBackground = Color(0xFFDFCBBB),
            keyOperatorContent = Color(0xFF331D15),
            danger = Color(0xFF9F1239),
            success = Color(0xFF3B6E52),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF1C1310),
            surface = Color(0xFF281B16),
            surfaceElevated = Color(0xFF35241D),
            outline = Color(0xFF4A3229),
            textPrimary = Color(0xFFFAEEE8),
            textSecondary = Color(0xFFCBB0A4),
            accent = Color(0xFFE58A72),
            onAccent = Color(0xFF2A1008),
            accentSoft = Color(0xFF4A251B),
            onAccentSoft = Color(0xFFFAD3C8),
            secondaryAccent = Color(0xFF9BC0AB),
            keyBackground = Color(0xFF33221C),
            keyContent = Color(0xFFFAEEE8),
            keyOperatorBackground = Color(0xFF473028),
            keyOperatorContent = Color(0xFFFAEEE8),
            danger = Color(0xFFF87171),
            success = Color(0xFF6EE7B7),
            isDark = true
        )
    )

    // 15. Rose Quartz (Editorial plum / balanced rose)
    val RoseQuartz = SomouPalettePair(
        id = SomouPaletteId.ROSE_QUARTZ,
        light = SomouColorTokens(
            background = Color(0xFFFDF6F8),
            surface = Color(0xFFF5E7EC),
            surfaceElevated = Color(0xFFFFFFFF),
            outline = Color(0xFFE3C8D2),
            textPrimary = Color(0xFF2E141E),
            textSecondary = Color(0xFF6E4756),
            accent = Color(0xFF9D174D),
            onAccent = Color(0xFFFFFFFF),
            accentSoft = Color(0xFFF8D6E4),
            onAccentSoft = Color(0xFF6E0F36),
            secondaryAccent = Color(0xFFBE185D),
            keyBackground = Color(0xFFEDDDE3),
            keyContent = Color(0xFF2E141E),
            keyOperatorBackground = Color(0xFFDEC5CF),
            keyOperatorContent = Color(0xFF2E141E),
            danger = Color(0xFFBE123C),
            success = Color(0xFF15803D),
            isDark = false
        ),
        dark = SomouColorTokens(
            background = Color(0xFF1A1014),
            surface = Color(0xFF25171D),
            surfaceElevated = Color(0xFF311E26),
            outline = Color(0xFF472C37),
            textPrimary = Color(0xFFFAECF1),
            textSecondary = Color(0xFFCDA8B7),
            accent = Color(0xFFF472B6),
            onAccent = Color(0xFF2D0619),
            accentSoft = Color(0xFF4B1E33),
            onAccentSoft = Color(0xFFFBCFE8),
            secondaryAccent = Color(0xFFF9A8D4),
            keyBackground = Color(0xFF2F1D25),
            keyContent = Color(0xFFFAECF1),
            keyOperatorBackground = Color(0xFF432A35),
            keyOperatorContent = Color(0xFFFAECF1),
            danger = Color(0xFFFB7185),
            success = Color(0xFF4ADE80),
            isDark = true
        )
    )

    val all: List<SomouPalettePair> = listOf(
        Azimov,
        Obsidian,
        ChocolateTruffle,
        SaltAndPepper,
        UnderTheMoonlight,
        GothicNoir,
        QuiteClear,
        WinterChill,
        FrozenLake,
        InkWash,
        Cupertino,
        FeiraVerde,
        Nord,
        Terracotta,
        RoseQuartz
    )

    fun byId(id: SomouPaletteId): SomouPalettePair =
        all.firstOrNull { it.id == id } ?: Azimov
}
