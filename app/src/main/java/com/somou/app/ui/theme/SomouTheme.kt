package com.somou.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.somou.app.domain.model.SomouPaletteId

private val LocalSomouColors = staticCompositionLocalOf { SomouPalettes.Asiimov.light }

object SomouThemeTokens {
    val colors: SomouColorTokens
        @Composable get() = LocalSomouColors.current
}

private fun SomouColorTokens.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentSoft,
            onPrimaryContainer = onAccentSoft,
            secondary = secondaryAccent,
            onSecondary = background,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = keyBackground,
            onSurfaceVariant = textSecondary,
            outline = outline,
            outlineVariant = outline,
            error = danger,
            onError = background
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentSoft,
            onPrimaryContainer = onAccentSoft,
            secondary = secondaryAccent,
            onSecondary = background,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = keyBackground,
            onSurfaceVariant = textSecondary,
            outline = outline,
            outlineVariant = outline,
            error = danger,
            onError = background
        )
    }
}

@Composable
fun SomouTheme(
    paletteId: SomouPaletteId,
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val tokens = SomouPalettes.byId(paletteId).resolve(darkTheme)
    val colorScheme = tokens.toMaterialColorScheme()

    CompositionLocalProvider(LocalSomouColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SomouTypography,
            shapes = SomouShapes,
            content = content
        )
    }
}
