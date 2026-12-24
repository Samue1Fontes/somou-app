package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.R
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val BrandOrangeLight = Color(0xFFEB5E0B)
private val BrandOrangeVibrant = Color(0xFFFF6200)
private val BrandInk = Color(0xFF111114)
private val SplashWhite = Color(0xFFFFFFFF)

// Exact measured proportions of the sculpted '?+' mark (525x768)
private const val MARK_ASPECT = 0.6836f
private const val PLUS_CENTER_X = 0.5000f
private const val PLUS_CENTER_Y = 0.8379f
private const val DOT_CENTER_Y = 0.8220f
private const val PLUS_ARM_LEN = 0.2747f
private const val PLUS_BAR_THICK = 0.0924f
private const val DOT_DIAMETER = 0.1800f

private val WORD_LETTERS = listOf("S", "o", "m", "o", "u")

private val EaseOutQuart = CubicBezierEasing(0.25f, 1f, 0.5f, 1f)
private val EaseOutQuint = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val EaseInOutSoft = CubicBezierEasing(0.45f, 0f, 0.2f, 1f)
private val EaseExitSoft = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * Proprietary Somou? sculpted '?+' mark rendered from separate high-res tintable layers.
 */
@Composable
fun SomouQuestionPlusMark(
    height: Dp,
    qColor: Color,
    plusColor: Color,
    modifier: Modifier = Modifier
) {
    val width = height * MARK_ASPECT
    Box(
        modifier = modifier
            .width(width)
            .height(height)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_somou_mark_q),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(qColor),
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.ic_somou_mark_plus),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(plusColor),
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Signature Somou? brand wordmark integrating the sculpted ?+ mark directly at the end.
 */
@Composable
fun SomouWordmark(
    fontSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val qColor = if (colors.isDark) BrandOrangeVibrant else BrandOrangeLight
    val plusColor = colors.textPrimary
    val markHeight = (fontSize.value * 0.98f).dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Text(
            text = "Somou",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = (-1.1).sp,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.width(2.dp))
        SomouQuestionPlusMark(
            height = markHeight,
            qColor = qColor,
            plusColor = plusColor,
            modifier = Modifier.offset(y = (-0.5).dp)
        )
    }
}

/**
 * Lively, modern, pure-white launch splash (~2.2s, 60/120fps, zero recompositions per frame):
 * 1. '?+' (orange '?' + black '+') springs joyfully into dead center with a curious tilt nod
 *    and a subtle expanding orange ripple ring.
 * 2. The black '+' rotates 90° and smoothly closes into a crisp black dot '●' with a playful
 *    squash-and-pop bounce, sympathetic '?' hop, and delicate pulse ring.
 * 3. The '?' glides right and settles into lockup scale while the letters S·o·m·o·u cascade
 *    upward with native kerning and spring bounce, grounded by a sleek orange accent dash.
 * 4. Brief confident hold on "Somou?", then a silky lift & fade into the live app.
 */
@Composable
fun SomouSplashOverlay(
    onRevealStart: () -> Unit,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // Lock splash wordmark proportions in dp -> sp so Android font scaling never breaks alignment
    val wordFontSize = remember(density) { with(density) { 44.dp.toSp() } }
    val wordStyle = remember(wordFontSize) {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = wordFontSize,
            letterSpacing = (-1.6).sp,
            color = BrandInk
        )
    }

    // Measure full word once with exact native kerning positions for each staggered letter
    val wordLayout = remember(textMeasurer, wordStyle) {
        textMeasurer.measure(text = "Somou", style = wordStyle)
    }
    val wordWidthPx = wordLayout.size.width.toFloat()
    val wordHeightPx = wordLayout.size.height.toFloat()
    val letterOffsetsX = remember(wordLayout) {
        List(WORD_LETTERS.size) { idx ->
            wordLayout.getHorizontalPosition(idx, usePrimaryDirection = true).roundToInt()
        }
    }

    val gapDp = 5.dp
    val markHeightDp = 44.dp
    val gapPx = with(density) { gapDp.toPx() }
    val centerOffsetPx = (wordWidthPx + gapPx) / 2f
    val heroScale = 1.90f
    val introDropPx = with(density) { -14.dp.toPx() }
    val qHopPx = with(density) { -7.dp.toPx() }
    val letterStartYPx = with(density) { 18.dp.toPx() }
    val rippleStrokePx = with(density) { 2.2.dp.toPx() }
    val markHeightPx = with(density) { markHeightDp.toPx() }
    val markBaselineDropPx = with(density) { 1.5.dp.toPx() }

    // Pure GPU-phase Animatables (never read in composition scope!)
    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.54f) }
    val introOffsetY = remember { Animatable(introDropPx) }
    val markTilt = remember { Animatable(-14f) }

    val ripple1Progress = remember { Animatable(0f) }
    val ripple2Progress = remember { Animatable(0f) }

    val plusRotation = remember { Animatable(0f) }
    val morphProgress = remember { Animatable(0f) }
    val dotPulseScale = remember { Animatable(1f) }
    val qHopY = remember { Animatable(0f) }

    val slideProgress = remember { Animatable(0f) }
    val letterAlphas = remember { List(WORD_LETTERS.size) { Animatable(0f) } }
    val letterOffsetsY = remember { List(WORD_LETTERS.size) { Animatable(letterStartYPx) } }
    val letterScales = remember { List(WORD_LETTERS.size) { Animatable(0.84f) } }

    val accentLineScale = remember { Animatable(0f) }
    val accentLineAlpha = remember { Animatable(0f) }

    val exitScale = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Ensure first two frames settle cleanly before starting motion clock
        withFrameNanos { }
        withFrameNanos { }

        // Beat 1: Energetic, joyful '?+' spring arrival + curious nod + orange ripple (0 - 480ms)
        launch { introAlpha.animateTo(1f, tween(170, easing = EaseOutQuart)) }
        launch {
            introScale.animateTo(
                1f,
                spring(dampingRatio = 0.56f, stiffness = 340f)
            )
        }
        launch {
            introOffsetY.animateTo(
                0f,
                spring(dampingRatio = 0.58f, stiffness = 320f)
            )
        }
        launch {
            markTilt.animateTo(
                0f,
                spring(dampingRatio = 0.52f, stiffness = 260f)
            )
        }
        launch {
            delay(100L)
            ripple1Progress.animateTo(1f, tween(680, easing = EaseOutQuint))
        }

        // Beat 2: Black '+' rotates 90° and closes into a crisp black dot '●'
        //         with lively pop + sympathetic '?' hop + subtle pulse ring (420 - 1020ms)
        delay(420L)
        launch {
            plusRotation.animateTo(
                90f,
                spring(dampingRatio = 0.62f, stiffness = 280f)
            )
        }
        launch {
            morphProgress.animateTo(1f, tween(420, easing = EaseInOutSoft))
        }
        launch {
            delay(320L)
            // Sympathetic pop on the newly formed dot + '?' jump
            launch { ripple2Progress.animateTo(1f, tween(520, easing = EaseOutQuint)) }
            launch {
                dotPulseScale.animateTo(1.28f, tween(110, easing = EaseOutQuart))
                dotPulseScale.animateTo(
                    1f,
                    spring(dampingRatio = 0.45f, stiffness = 420f)
                )
            }
            launch {
                qHopY.animateTo(qHopPx, tween(120, easing = EaseOutQuart))
                qHopY.animateTo(
                    0f,
                    spring(dampingRatio = 0.46f, stiffness = 360f)
                )
            }
        }

        // Beat 3: '?' glides right with a slight braking lean while S·o·m·o·u cascade in (980 - 1660ms)
        delay(560L)
        launch { slideProgress.animateTo(1f, tween(560, easing = EaseOutQuint)) }
        launch {
            // Subtle dynamic forward lean while sliding right, then crisp stop
            markTilt.animateTo(7f, tween(180, easing = EaseOutQuart))
            markTilt.animateTo(
                0f,
                spring(dampingRatio = 0.56f, stiffness = 320f)
            )
        }
        launch {
            // Staggered letter cascade starts once '?' clears the word area
            delay(130L)
            WORD_LETTERS.indices.forEach { i ->
                launch {
                    delay(i * 42L)
                    launch { letterAlphas[i].animateTo(1f, tween(220, easing = EaseOutQuart)) }
                    launch {
                        letterOffsetsY[i].animateTo(
                            0f,
                            spring(dampingRatio = 0.60f, stiffness = 360f)
                        )
                    }
                    letterScales[i].animateTo(
                        1f,
                        spring(dampingRatio = 0.58f, stiffness = 360f)
                    )
                }
            }
        }
        launch {
            delay(360L)
            launch { accentLineAlpha.animateTo(1f, tween(180, easing = EaseOutQuart)) }
            accentLineScale.animateTo(1f, tween(420, easing = EaseOutQuint))
        }

        // Beat 4: Confident hold on complete "Somou?", then silky lift & fade into the app (1660 - 2240ms)
        delay(880L)
        onRevealStart()
        launch { exitScale.animateTo(1.055f, tween(360, easing = EaseExitSoft)) }
        exitAlpha.animateTo(0f, tween(360, easing = EaseExitSoft))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
            }
            .background(SplashWhite),
        contentAlignment = Alignment.Center
    ) {
        // Subtle crisp expanding rings on pure white (gives life without clutter!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            val r1 = ripple1Progress.value
            if (r1 > 0.005f && r1 < 0.995f) {
                val radius = markHeightPx * (0.75f + r1 * 1.95f)
                val alpha = (1f - r1) * (1f - r1) * 0.28f
                drawCircle(
                    color = BrandOrangeVibrant.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = rippleStrokePx * (1.2f - r1 * 0.6f))
                )
            }

            val r2 = ripple2Progress.value
            if (r2 > 0.005f && r2 < 0.995f) {
                val dotWorldY = center.y + (DOT_CENTER_Y - 0.5f) * markHeightPx * heroScale
                val radius = markHeightPx * (0.28f + r2 * 1.35f)
                val alpha = (1f - r2) * (1f - r2) * 0.22f
                drawCircle(
                    color = BrandInk.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(center.x, dotWorldY),
                    style = Stroke(width = rippleStrokePx * (1f - r2 * 0.5f))
                )
            }
        }

        // Complete brand lockup centered mathematically with zero clipping bugs
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                alpha = introAlpha.value
                val s = introScale.value * exitScale.value
                scaleX = s
                scaleY = s
                translationY = introOffsetY.value
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Native-kerned staggered letters S · o · m · o · u
                Box(
                    modifier = Modifier
                        .width(with(density) { wordWidthPx.toDp() })
                        .height(with(density) { wordHeightPx.toDp() })
                ) {
                    WORD_LETTERS.forEachIndexed { i, ch ->
                        Text(
                            text = ch,
                            style = wordStyle,
                            softWrap = false,
                            modifier = Modifier
                                .offset { IntOffset(letterOffsetsX[i], 0) }
                                .graphicsLayer {
                                    alpha = letterAlphas[i].value
                                    translationY = letterOffsetsY[i].value
                                    val ls = letterScales[i].value
                                    scaleX = ls
                                    scaleY = ls
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(gapDp))

                // Hero sculpted '?' with live morphing black '+' -> black '●'
                Box(
                    modifier = Modifier
                        .width(markHeightDp * MARK_ASPECT)
                        .height(markHeightDp)
                        .graphicsLayer {
                            val p = slideProgress.value
                            val s = heroScale + (1f - heroScale) * p
                            translationX = -centerOffsetPx * (1f - p)
                            scaleX = s
                            scaleY = s
                            rotationZ = markTilt.value
                            translationY = markBaselineDropPx * p
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_somou_mark_q),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(BrandOrangeVibrant),
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                translationY = qHopY.value
                            }
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val m = morphProgress.value
                        val pulse = dotPulseScale.value
                        val h = size.height
                        val cx = size.width * PLUS_CENTER_X
                        val cy = h * (PLUS_CENTER_Y + (DOT_CENTER_Y - PLUS_CENTER_Y) * m)

                        val armLen = h * (PLUS_ARM_LEN + (DOT_DIAMETER - PLUS_ARM_LEN) * m) * pulse
                        val armThick = h * (PLUS_BAR_THICK + (DOT_DIAMETER - PLUS_BAR_THICK) * m) * pulse
                        val cornerRadius = (armThick * 0.18f) + (armThick / 2f - armThick * 0.18f) * m
                        val pivot = Offset(cx, cy)

                        rotate(degrees = plusRotation.value, pivot = pivot) {
                            drawRoundRect(
                                color = BrandInk,
                                topLeft = Offset(cx - armLen / 2f, cy - armThick / 2f),
                                size = Size(armLen, armThick),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                            )
                            drawRoundRect(
                                color = BrandInk,
                                topLeft = Offset(cx - armThick / 2f, cy - armLen / 2f),
                                size = Size(armThick, armLen),
                                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                            )
                        }
                    }
                }
            }

            // Sleek thin orange accent dash sweeping cleanly beneath the lockup
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 10.dp)
                    .width(with(density) { (wordWidthPx * 0.42f).toDp() })
                    .height(3.dp)
                    .graphicsLayer {
                        alpha = accentLineAlpha.value
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = accentLineScale.value
                    }
            ) {
                drawRoundRect(
                    color = BrandOrangeVibrant,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }
    }
}
