package com.somou.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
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
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.theme.TabularAmountStyle
import com.somou.app.ui.util.SomouHaptics

/**
 * Clean, zero-redundancy group card:
 * - Collapsed with a single price: shows inline iFood stepper `[ 🗑️ / − | qty | + ]`.
 * - Collapsed with multiple prices: shows count + subtotal (tap to expand).
 * - Expanded: NO duplicate header stepper and NO manual mode toggle — each individual price
 *   has its own stepper & edit button, with `+ Outro valor`, `Renomear` and `Remover` below.
 */
@Composable
fun CartGroupCard(
    group: CartGroup,
    expanded: Boolean,
    isActiveTarget: Boolean,
    isHighlighted: Boolean = false,
    isDragging: Boolean = false,
    hapticsEnabled: Boolean = true,
    readOnly: Boolean = false,
    onToggleExpand: () -> Unit,
    onAddMore: () -> Unit = {},
    onIncrementGroupUnit: () -> Unit = {},
    onDecrementGroupUnit: () -> Unit = {},
    onIncrementItem: (CartItem) -> Unit = {},
    onDecrementItem: (CartItem) -> Unit = {},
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

    val containerColor by animateColorAsState(
        targetValue = if (isHighlighted) colors.accentSoft.copy(alpha = 0.55f) else colors.surfaceElevated,
        animationSpec = tween(durationMillis = if (isHighlighted) 160 else 520),
        label = "card_highlight_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isDragging -> colors.accent
            isHighlighted -> colors.accent
            isActiveTarget -> colors.accent.copy(alpha = 0.85f)
            else -> colors.outline
        },
        animationSpec = tween(durationMillis = if (isHighlighted) 160 else 480),
        label = "card_border_color"
    )
    val border = BorderStroke(
        width = if (isDragging || isHighlighted || isActiveTarget) 1.6.dp else 1.dp,
        color = borderColor
    )

    val singlePriceGroup = group.hasUniformPrice && group.items.size == 1

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = border,
        shadowElevation = elevation
    ) {
        Column {
            // Summary header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(
                        start = if (readOnly) 14.dp else 8.dp,
                        end = 12.dp,
                        top = 12.dp,
                        bottom = 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!readOnly) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Segure e arraste para reordenar",
                        tint = if (isDragging) colors.accent else colors.textSecondary.copy(alpha = 0.42f),
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 2.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontStyle = if (group.isNamed) FontStyle.Normal else FontStyle.Italic
                        ),
                        color = if (group.isNamed) colors.textPrimary else colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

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
                            text = when {
                                singlePriceGroup && group.totalUnits > 1 ->
                                    "${CurrencyFormatter.formatCents(group.primaryUnitPriceCents)} cada"
                                singlePriceGroup ->
                                    "${group.totalUnits} un."
                                else ->
                                    "${group.items.size} valores • ${group.totalUnits} un."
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

                // Right slot — ZERO duplication with expanded body!
                when {
                    readOnly -> {
                        Text(
                            text = "${group.totalUnits}×",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary
                        )
                    }
                    // Collapsed single-price item: inline iFood stepper right on the card!
                    !expanded && singlePriceGroup -> {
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
                    }
                    // Expanded or multi-price group: simple clean chevron!
                    else -> {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Recolher" else "Ver itens",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Expanded entries & clean single-row actions
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.background.copy(alpha = 0.6f))
                ) {
                    HorizontalDivider(color = colors.outline, thickness = 0.7.dp)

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
                        HorizontalDivider(color = colors.outline, thickness = 0.7.dp)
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
                                        text = "Outro valor",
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
                                TextButton(onClick = onRemoveGroup) {
                                    Text(
                                        text = "Remover",
                                        color = colors.danger,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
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
