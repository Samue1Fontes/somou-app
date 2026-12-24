package com.somou.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.domain.model.CartGroup
import com.somou.app.domain.model.CartItem
import com.somou.app.domain.util.CartGrouper
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.theme.TabularAmountStyle
import com.somou.app.ui.util.SomouHaptics

@Composable
fun CartGroupCard(
    group: CartGroup,
    expanded: Boolean,
    isActiveTarget: Boolean,
    isDragging: Boolean = false,
    hapticsEnabled: Boolean = true,
    readOnly: Boolean = false,
    onToggleExpand: () -> Unit,
    onAddMore: () -> Unit = {},
    onIncrementGroupUnit: () -> Unit = {},
    onDecrementGroupUnit: () -> Unit = {},
    onIncrementItem: (CartItem) -> Unit = {},
    onDecrementItem: (CartItem) -> Unit = {},
    onToggleFixedPrice: (Boolean) -> Unit = {},
    onEditItem: (CartItem) -> Unit = {},
    onRenameGroup: () -> Unit = {},
    onRemoveGroup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val view = LocalView.current

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.025f else 1f,
        label = "card_drag_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 0.dp,
        label = "card_drag_elevation"
    )

    val border = when {
        isDragging -> BorderStroke(1.8.dp, colors.accent)
        isActiveTarget -> BorderStroke(1.5.dp, colors.accent.copy(alpha = 0.75f))
        else -> BorderStroke(1.dp, colors.outline)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(16.dp),
        color = when {
            isDragging -> colors.surfaceElevated
            isActiveTarget -> colors.accentSoft.copy(alpha = 0.25f)
            else -> colors.surfaceElevated
        },
        border = border,
        shadowElevation = elevation
    ) {
        Column {
            // Main compact card row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(start = if (readOnly) 14.dp else 8.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!readOnly) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Segure e arraste para reordenar",
                        tint = if (isDragging) colors.accent else colors.textSecondary.copy(alpha = 0.45f),
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 2.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = group.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontStyle = if (group.isNamed) FontStyle.Normal else FontStyle.Italic
                            ),
                            color = if (group.isNamed) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isActiveTarget && !readOnly) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.accent
                            ) {
                                Text(
                                    text = "ATIVO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colors.onAccent,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = CurrencyFormatter.formatCents(group.subtotalCents),
                            style = TabularAmountStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (group.isFixedPrice) {
                                if (group.totalUnits > 1) {
                                    "${CurrencyFormatter.formatCents(group.primaryUnitPriceCents)} cada"
                                } else {
                                    "Mesmo preço"
                                }
                            } else {
                                "${group.totalUnits} itens • varia"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Inline action: iFood stepper for fixed-price groups OR "+ Novo preço" for variable groups
                if (!readOnly) {
                    if (group.isFixedPrice) {
                        IFoodStepper(
                            quantity = group.totalUnits,
                            onDecrement = {
                                SomouHaptics.keyPress(view, hapticsEnabled)
                                onDecrementGroupUnit()
                            },
                            onIncrement = {
                                SomouHaptics.keyPress(view, hapticsEnabled)
                                onIncrementGroupUnit()
                            }
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.accentSoft,
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                    onAddMore()
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Adicionar novo preço",
                                    tint = colors.onAccentSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Novo valor",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.onAccentSoft
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "${group.totalUnits}×",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textSecondary
                    )
                }
            }

            // Expanded entries & Fixed/Variable mode toggle
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.background.copy(alpha = 0.65f))
                ) {
                    HorizontalDivider(color = colors.outline, thickness = 0.8.dp)

                    if (!readOnly && group.isNamed) {
                        // Price mode toggle (Fixed vs Variable)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Preços:",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surface)
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                ModePill(
                                    label = "Mesmo preço",
                                    selected = group.isFixedPrice,
                                    onClick = {
                                        SomouHaptics.keyPress(view, hapticsEnabled)
                                        onToggleFixedPrice(true)
                                    }
                                )
                                ModePill(
                                    label = "Diferentes",
                                    selected = !group.isFixedPrice,
                                    onClick = {
                                        SomouHaptics.keyPress(view, hapticsEnabled)
                                        onToggleFixedPrice(false)
                                    }
                                )
                            }
                        }
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.6f), thickness = 0.6.dp)
                    }

                    // Individual entries list
                    group.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = CurrencyFormatter.formatCents(item.unitPriceCents),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textPrimary
                                )
                                if (item.quantity > 1) {
                                    Text(
                                        text = "${item.quantity} × = ${CurrencyFormatter.formatCents(item.subtotalCents)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            if (!readOnly) {
                                IconButton(
                                    onClick = { onEditItem(item) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar item",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                IFoodStepper(
                                    quantity = item.quantity,
                                    compact = true,
                                    onDecrement = {
                                        SomouHaptics.keyPress(view, hapticsEnabled)
                                        onDecrementItem(item)
                                    },
                                    onIncrement = {
                                        SomouHaptics.keyPress(view, hapticsEnabled)
                                        onIncrementItem(item)
                                    }
                                )
                            } else {
                                Text(
                                    text = if (item.quantity > 1) {
                                        "${item.quantity}× • ${CurrencyFormatter.formatCents(item.subtotalCents)}"
                                    } else {
                                        CurrencyFormatter.formatCents(item.subtotalCents)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                        }

                        if (index < group.items.lastIndex) {
                            HorizontalDivider(
                                color = colors.outline.copy(alpha = 0.5f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }

                    if (!readOnly) {
                        HorizontalDivider(color = colors.outline, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (group.isNamed) {
                                TextButton(onClick = onAddMore) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Outro preço",
                                        color = colors.accent,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                                Row {
                                    TextButton(onClick = onRenameGroup) {
                                        Text(
                                            text = "Renomear",
                                            color = colors.textSecondary,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    TextButton(onClick = onRemoveGroup) {
                                        Text(
                                            text = "Remover",
                                            color = colors.danger,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            } else {
                                TextButton(onClick = { onEditItem(group.items.first()) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Dar nome / editar",
                                        color = colors.accent,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Text(
                                    text = CartGrouper.formatComposition(group),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean iFood-style quantity stepper: [ 🗑️ | 1 | + ] or [ − | 2 | + ].
 */
@Composable
fun IFoodStepper(
    quantity: Int,
    compact: Boolean = false,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val btnHeight = if (compact) 32.dp else 36.dp
    val btnWidth = if (compact) 30.dp else 34.dp
    val iconSize = if (compact) 16.dp else 18.dp
    val isSingle = quantity <= 1

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = btnWidth, height = btnHeight)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .clickable(onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSingle) Icons.Rounded.DeleteOutline else Icons.Rounded.Remove,
                    contentDescription = if (isSingle) "Remover" else "Diminuir quantidade",
                    tint = if (isSingle) colors.danger else colors.accent,
                    modifier = Modifier.size(iconSize)
                )
            }

            Text(
                text = "$quantity",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = if (compact) 4.dp else 6.dp)
            )

            Box(
                modifier = Modifier
                    .size(width = btnWidth, height = btnHeight)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                    .clickable(onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Aumentar quantidade",
                    tint = colors.accent,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.accent else colors.surface,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) colors.onAccent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
