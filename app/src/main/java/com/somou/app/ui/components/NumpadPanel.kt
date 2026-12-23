package com.somou.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.ui.theme.InputPriceTextStyle
import com.somou.app.ui.theme.KeypadDigitTextStyle
import com.somou.app.ui.theme.SomouThemeTokens

@Composable
fun NumpadPanel(
    priceCents: Long,
    quantity: Int,
    pendingSubtotalCents: Long,
    canSubmit: Boolean,
    hapticsEnabled: Boolean,
    onDigitPressed: (Int) -> Unit,
    onDoubleZeroPressed: () -> Unit,
    onBackspacePressed: () -> Unit,
    onClearPressed: () -> Unit,
    onIncrementQuantity: () -> Unit,
    onDecrementQuantity: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val haptics = LocalHapticFeedback.current

    fun tick(strong: Boolean = false) {
        if (!hapticsEnabled) return
        haptics.performHapticFeedback(
            if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Price Display + Quantity Stepper row
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(
                width = 1.dp,
                color = if (canSubmit) colors.accent.copy(alpha = 0.5f) else colors.outline
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "R\$",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp, end = 4.dp)
                        )
                        Text(
                            text = CurrencyFormatter.formatCentsPlain(priceCents),
                            style = InputPriceTextStyle,
                            color = if (canSubmit) colors.textPrimary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (quantity > 1) {
                        Text(
                            text = if (canSubmit) {
                                "$quantity × = ${CurrencyFormatter.formatCents(pendingSubtotalCents)}"
                            } else {
                                "Quantidade: $quantity unidades"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.accent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quantity stepper (compact, thumb-friendly 40dp+ targets)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 42.dp)
                                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                                .clickable(enabled = quantity > 1) {
                                    tick()
                                    onDecrementQuantity()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Diminuir quantidade",
                                tint = if (quantity > 1) colors.textPrimary else colors.textSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "${quantity}×",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (quantity > 1) colors.accent else colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 42.dp)
                                .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                                .clickable {
                                    tick()
                                    onIncrementQuantity()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Aumentar quantidade",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Thumb-zone POS numpad: 3 digit columns + 1 action column (C, ⌫, tall + Somar)
        val keyHeight = 52.dp
        val gap = 8.dp
        val totalGridHeight = (keyHeight * 4) + (gap * 3)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalGridHeight),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            // Left: Digits 7-9, 4-6, 1-3, 00-0-⌫
            Column(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("7", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(7) }
                    DigitKey("8", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(8) }
                    DigitKey("9", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(9) }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("4", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(4) }
                    DigitKey("5", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(5) }
                    DigitKey("6", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(6) }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("1", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(1) }
                    DigitKey("2", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(2) }
                    DigitKey("3", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(3) }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey(
                        label = "00",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        background = colors.keyOperatorBackground
                    ) { tick(); onDoubleZeroPressed() }
                    DigitKey("0", Modifier.weight(1f).fillMaxHeight()) { tick(); onDigitPressed(0) }
                    KeySurface(
                        background = colors.keyOperatorBackground,
                        onClick = { tick(); onBackspacePressed() },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Apagar último dígito",
                            tint = colors.keyOperatorContent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Right: Clear (C) + Tall Primary "+ Somar" CTA
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                KeySurface(
                    background = colors.keyOperatorBackground,
                    onClick = { tick(); onClearPressed() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "C",
                        style = KeypadDigitTextStyle.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.keyOperatorContent
                    )
                }

                // Tall confirm CTA right under the right thumb
                val ctaColor = if (canSubmit) colors.accent else colors.accent.copy(alpha = 0.35f)
                val ctaContentColor = if (canSubmit) colors.onAccent else colors.onAccent.copy(alpha = 0.7f)
                KeySurface(
                    background = ctaColor,
                    onClick = {
                        if (canSubmit) {
                            tick(strong = true)
                            onSubmit()
                        }
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = ctaContentColor,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Somar",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ctaContentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitKey(
    label: String,
    modifier: Modifier = Modifier,
    background: Color? = null,
    onClick: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    KeySurface(
        background = background ?: colors.keyBackground,
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = KeypadDigitTextStyle,
            color = colors.keyContent
        )
    }
}

@Composable
private fun KeySurface(
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        shape = shape,
        color = background
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
