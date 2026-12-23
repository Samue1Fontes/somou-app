package com.somou.app.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun CartGroupCard(
    group: CartGroup,
    expanded: Boolean,
    isActiveTarget: Boolean,
    readOnly: Boolean = false,
    onToggleExpand: () -> Unit,
    onAddMore: () -> Unit = {},
    onEditItem: (CartItem) -> Unit = {},
    onRemoveItem: (CartItem) -> Unit = {},
    onRenameGroup: () -> Unit = {},
    onRemoveGroup: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val border = if (isActiveTarget) {
        BorderStroke(1.5.dp, colors.accent.copy(alpha = 0.7f))
    } else {
        BorderStroke(1.dp, colors.outline)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isActiveTarget) colors.accentSoft.copy(alpha = 0.25f) else colors.surfaceElevated,
        border = border
    ) {
        Column {
            // Main summary row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Unit count badge
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (group.isNamed) colors.accentSoft else colors.keyBackground
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${group.totalUnits}×",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (group.isNamed) colors.onAccentSoft else colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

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

                    Text(
                        text = CartGrouper.formatComposition(group),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = CurrencyFormatter.formatCents(group.subtotalCents),
                    style = TabularAmountStyle,
                    color = colors.textPrimary
                )

                Spacer(modifier = Modifier.width(2.dp))

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Recolher" else "Expandir",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Expanded entries & actions
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface.copy(alpha = 0.55f))
                ) {
                    HorizontalDivider(color = colors.outline, thickness = 0.8.dp)

                    group.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (item.quantity > 1) {
                                        "${item.quantity} × ${CurrencyFormatter.formatCents(item.unitPriceCents)}"
                                    } else {
                                        CurrencyFormatter.formatCents(item.unitPriceCents)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textPrimary
                                )
                                if (item.quantity > 1) {
                                    Text(
                                        text = "Subtotal: ${CurrencyFormatter.formatCents(item.subtotalCents)}",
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
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar item",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveItem(item) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remover item",
                                        tint = colors.danger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = CurrencyFormatter.formatCents(item.subtotalCents),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                            }
                        }
                        if (index < group.items.lastIndex) {
                            HorizontalDivider(
                                color = colors.outline.copy(alpha = 0.5f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    if (!readOnly) {
                        HorizontalDivider(color = colors.outline, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (group.isNamed) {
                                TextButton(onClick = onAddMore) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Adicionar mais",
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
                                    if (group.items.size > 1) {
                                        TextButton(onClick = onRemoveGroup) {
                                            Text(
                                                text = "Remover tudo",
                                                color = colors.danger,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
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
                                Spacer(modifier = Modifier.height(1.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
