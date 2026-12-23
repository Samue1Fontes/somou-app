package com.somou.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.somou.app.domain.model.SomouPaletteId
import com.somou.app.domain.model.ThemeAppearance
import com.somou.app.domain.model.ThemePreference
import com.somou.app.ui.theme.SomouPalettePair
import com.somou.app.ui.theme.SomouPalettes
import com.somou.app.ui.theme.SomouThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
    preference: ThemePreference,
    onDismiss: () -> Unit,
    onSelectAppearance: (ThemeAppearance) -> Unit,
    onSelectPalette: (SomouPaletteId?) -> Unit,
    onToggleHaptics: (Boolean) -> Unit
) {
    val colors = SomouThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Aparência e Temas",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Text(
                text = "Cada paleta tem seu modo claro e escuro harmonizado.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Light / Dark / System segmented control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ThemeAppearance.entries.forEach { mode ->
                    val selected = preference.appearance == mode
                    val icon = when (mode) {
                        ThemeAppearance.SYSTEM -> Icons.Rounded.SettingsBrightness
                        ThemeAppearance.LIGHT -> Icons.Rounded.LightMode
                        ThemeAppearance.DARK -> Icons.Rounded.DarkMode
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) colors.surfaceElevated else colors.surface,
                        shadowElevation = if (selected) 1.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectAppearance(mode) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) colors.textPrimary else colors.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Haptics toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vibração nas teclas",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Retorno tátil sutil ao digitar preços",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                Switch(
                    checked = preference.hapticsEnabled,
                    onCheckedChange = onToggleHaptics,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onAccent,
                        checkedTrackColor = colors.accent
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.outline, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Default pairing row: Azimov (Light) + Obsidian (Dark)
                item(key = "default_pair") {
                    val isDefaultSelected = preference.selectedPalette == null
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDefaultSelected) colors.accentSoft.copy(alpha = 0.45f) else colors.surface,
                        border = BorderStroke(
                            width = if (isDefaultSelected) 1.5.dp else 1.dp,
                            color = if (isDefaultSelected) colors.accent else colors.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPalette(null) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DualSwatchPreview(
                                lightBg = SomouPalettes.Azimov.light.background,
                                lightAccent = SomouPalettes.Azimov.light.accent,
                                darkBg = SomouPalettes.Obsidian.dark.background,
                                darkAccent = SomouPalettes.Obsidian.dark.accent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Padrão Somou (Auto)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Azimov no claro • Obsidian no escuro",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            if (isDefaultSelected) {
                                SelectedBadge()
                            }
                        }
                    }
                }

                // All 15 individual palettes (each with Light + Dark!)
                items(SomouPalettes.all, key = { it.id.name }) { pair ->
                    PaletteRow(
                        pair = pair,
                        selected = preference.selectedPalette == pair.id,
                        onClick = { onSelectPalette(pair.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteRow(
    pair: SomouPalettePair,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.accentSoft.copy(alpha = 0.45f) else colors.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.accent else colors.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DualSwatchPreview(
                lightBg = pair.light.background,
                lightAccent = pair.light.accent,
                darkBg = pair.dark.background,
                darkAccent = pair.dark.accent
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pair.id.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pair.id.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                SelectedBadge()
            }
        }
    }
}

@Composable
private fun DualSwatchPreview(
    lightBg: androidx.compose.ui.graphics.Color,
    lightAccent: androidx.compose.ui.graphics.Color,
    darkBg: androidx.compose.ui.graphics.Color,
    darkAccent: androidx.compose.ui.graphics.Color
) {
    val borderColor = SomouThemeTokens.colors.outline
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
    ) {
        Box(
            modifier = Modifier
                .size(width = 26.dp, height = 38.dp)
                .background(lightBg),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(lightAccent)
            )
        }
        Box(
            modifier = Modifier
                .size(width = 26.dp, height = 38.dp)
                .background(darkBg),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(darkAccent)
            )
        }
    }
}

@Composable
private fun SelectedBadge() {
    val colors = SomouThemeTokens.colors
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(colors.accent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Selecionado",
            tint = colors.onAccent,
            modifier = Modifier.size(16.dp)
        )
    }
}
