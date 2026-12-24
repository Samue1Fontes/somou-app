package com.somou.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.domain.util.CurrencyFormatter
import com.somou.app.ui.theme.InputPriceTextStyle
import com.somou.app.ui.theme.KeypadDigitTextStyle
import com.somou.app.ui.theme.SomouThemeTokens
import com.somou.app.ui.util.SomouHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    // Responsive key height matching standard phone calculator ergonomics across screen sizes
    val keyHeight = when {
        screenHeightDp < 680 -> 44.dp
        screenHeightDp < 780 -> 50.dp
        else -> 54.dp
    }
    val gap = 7.dp
    val totalGridHeight = (keyHeight * 4) + (gap * 3)

    // Soft pulse on typing + smooth danger border flash & shake when tapping Adicionar at R$ 0,00 (ZERO toast!)
    val priceScale = remember { Animatable(1f) }
    val shakeOffset = remember { Animatable(0f) }
    var showEmptyHighlight by remember { mutableStateOf(false) }
    var lastErrorVibrateAtMs by remember { mutableLongStateOf(0L) }

    val displayBorderColor by animateColorAsState(
        targetValue = when {
            showEmptyHighlight -> colors.danger
            canSubmit -> colors.accent
            else -> colors.outline
        },
        animationSpec = tween(durationMillis = if (showEmptyHighlight) 120 else 360),
        label = "price_border_color"
    )
    val currencyTint by animateColorAsState(
        targetValue = when {
            showEmptyHighlight -> colors.danger
            canSubmit -> colors.accent
            else -> colors.textSecondary
        },
        animationSpec = tween(durationMillis = if (showEmptyHighlight) 120 else 360),
        label = "currency_tint"
    )

    LaunchedEffect(priceCents) {
        if (priceCents > 0L) {
            showEmptyHighlight = false
            priceScale.snapTo(1.055f)
            priceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
    }

    LaunchedEffect(showEmptyHighlight) {
        if (showEmptyHighlight) {
            delay(460L)
            showEmptyHighlight = false
        }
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
                width = if (canSubmit || showEmptyHighlight) 1.6.dp else 1.dp,
                color = displayBorderColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffset.value }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = priceScale.value
                            scaleY = priceScale.value
                        }
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "R\$",
                            style = MaterialTheme.typography.titleMedium,
                            color = currencyTint,
                            modifier = Modifier.padding(bottom = 4.dp, end = 4.dp)
                        )
                        Text(
                            text = CurrencyFormatter.formatCentsPlain(priceCents),
                            style = InputPriceTextStyle,
                            color = when {
                                showEmptyHighlight -> colors.danger
                                canSubmit -> colors.textPrimary
                                else -> colors.textSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (quantity > 1) {
                        Text(
                            text = if (canSubmit) {
                                "$quantity un. = ${CurrencyFormatter.formatCents(pendingSubtotalCents)}"
                            } else {
                                "Quantidade: $quantity un."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.accent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 38.dp)
                                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                                .clickable(enabled = quantity > 1) {
                                    SomouHaptics.keyPress(view, hapticsEnabled)
                                    onDecrementQuantity()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Diminuir quantidade",
                                tint = if (quantity > 1) colors.textPrimary else colors.textSecondary.copy(alpha = 0.35f),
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
                                .size(width = 36.dp, height = 38.dp)
                                .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                                .clickable {
                                    SomouHaptics.keyPress(view, hapticsEnabled)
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

        // Responsive calculator keypad anchored cleanly to the bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalGridHeight),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Column(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("7", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(7)
                    }
                    DigitKey("8", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(8)
                    }
                    DigitKey("9", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(9)
                    }
                }
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("4", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(4)
                    }
                    DigitKey("5", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(5)
                    }
                    DigitKey("6", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(6)
                    }
                }
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey("1", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(1)
                    }
                    DigitKey("2", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(2)
                    }
                    DigitKey("3", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(3)
                    }
                }
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DigitKey(
                        label = "00",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        background = colors.keyOperatorBackground
                    ) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDoubleZeroPressed()
                    }
                    DigitKey("0", Modifier.weight(1f).fillMaxHeight()) {
                        SomouHaptics.keyPress(view, hapticsEnabled); onDigitPressed(0)
                    }
                    KeySurface(
                        background = colors.keyOperatorBackground,
                        onClick = { SomouHaptics.keyPress(view, hapticsEnabled); onBackspacePressed() },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Apagar último dígito",
                            tint = colors.keyOperatorContent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                KeySurface(
                    background = colors.keyOperatorBackground,
                    onClick = { SomouHaptics.keyPress(view, hapticsEnabled); onClearPressed() },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Text(
                        text = "Limpar",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = colors.keyOperatorContent,
                        maxLines = 1
                    )
                }

                // Always vibrant & active — pure soft shake + border flash when tapped at R$ 0,00 (ZERO toast!)
                KeySurface(
                    background = colors.accent,
                    onClick = {
                        if (canSubmit) {
                            SomouHaptics.confirm(view, hapticsEnabled)
                        } else {
                            showEmptyHighlight = true
                            val now = System.currentTimeMillis()
                            if (now - lastErrorVibrateAtMs >= 500L) {
                                lastErrorVibrateAtMs = now
                                SomouHaptics.errorNudge(view, hapticsEnabled)
                            }
                            scope.launch {
                                shakeOffset.snapTo(0f)
                                shakeOffset.animateTo(-10f, spring(stiffness = 2200f))
                                shakeOffset.animateTo(10f, spring(stiffness = 2200f))
                                shakeOffset.animateTo(-6f, spring(stiffness = 1800f))
                                shakeOffset.animateTo(0f, spring(stiffness = 1500f))
                            }
                        }
                        onSubmit()
                    },
                    modifier = Modifier.weight(3f).fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.onAccent,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Adicionar",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.onAccent,
                            maxLines = 1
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
            style = KeypadDigitTextStyle.copy(fontSize = 22.sp),
            color = colors.keyContent
        )
    }
}

@Composable
private fun KeySurface(
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "key_press_scale"
    )
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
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
