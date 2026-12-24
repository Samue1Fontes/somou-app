package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.R
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

private val BrandOrangeLight = Color(0xFFEB5E0B)
private val BrandOrangeVibrant = Color(0xFFFF6200)
private val BrandInk = Color(0xFF111114)
private val SplashWhite = Color(0xFFFFFFFF)

private const val MARK_ASPECT = 0.6835f
private const val PLUS_PIVOT_X = 0.5000f
private const val PLUS_PIVOT_Y = 0.8377f

private val LuxuryEaseOutQuint = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val SmoothIrisEasing = CubicBezierEasing(0.32f, 0f, 0.16f, 1f)

/**
 * Proprietary Somou? sculpted '?+' mark rendered from separate high-res tintable layers.
 * Accepts lambda state readers so animations run strictly inside graphicsLayer (zero recompositions).
 */
@Composable
fun SomouQuestionPlusMark(
    height: Dp,
    qColor: Color,
    plusColor: Color,
    modifier: Modifier = Modifier,
    plusScale: () -> Float = { 1f },
    plusRotation: () -> Float = { 0f },
    qOffsetY: () -> Float = { 0f },
    plusOffsetY: () -> Float = { 0f }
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
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = qOffsetY()
                }
        )
        Image(
            painter = painterResource(id = R.drawable.ic_somou_mark_plus),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(plusColor),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(PLUS_PIVOT_X, PLUS_PIVOT_Y)
                    val s = plusScale()
                    scaleX = s
                    scaleY = s
                    rotationZ = plusRotation()
                    translationY = plusOffsetY()
                }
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
 * Ultra-smooth 60/120fps launch splash (~2.15s) aligned with the inverted white app icon
 * (#FFFFFF background, #FF6200 '?', #111114 '+').
 *
 * Every Animatable is read exclusively inside graphicsLayer / drawWithContent / Canvas
 * so there are ZERO recompositions per frame during the entire sequence.
 */
@Composable
fun SomouSplashOverlay(
    onRevealStart: () -> Unit,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    val wordStyle = remember {
        TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = 48.sp,
            letterSpacing = (-1.8).sp,
            color = BrandInk
        )
    }

    // Synchronous frame-0 measurement — zero layout jump when the animation starts
    val wordWidthPx = remember(textMeasurer, density) {
        textMeasurer.measure(text = "Somou", style = wordStyle).size.width.toFloat()
    }
    val gapDp = 7.dp
    val markHeightDp = 50.dp
    val gapPx = with(density) { gapDp.toPx() }
    val markHeightPx = with(density) { markHeightDp.toPx() }
    val markWidthPx = markHeightPx * MARK_ASPECT
    val centerOffsetPx = (wordWidthPx + gapPx) / 2f
    val markNaturalCenterX = wordWidthPx + gapPx + markWidthPx / 2f
    val heroScale = 1.78f
    val slideWordPx = with(density) { 26.dp.toPx() }
    val qHopPx = with(density) { 5.dp.toPx() }
    val plusDropPx = with(density) { 7.dp.toPx() }

    // GPU-only Animatables (never read directly in composition scope!)
    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.70f) }
    val haloAlpha = remember { Animatable(0f) }
    val haloScale = remember { Animatable(0.65f) }
    val plusScale = remember { Animatable(0.55f) }
    val plusRotation = remember { Animatable(-90f) }
    val plusOffsetY = remember { Animatable(plusDropPx) }
    val revealProgress = remember { Animatable(0f) }
    val qBounceY = remember { Animatable(0f) }
    val underlineProgress = remember { Animatable(0f) }
    val underlineAlpha = remember { Animatable(0f) }
    val lockupPulse = remember { Animatable(1f) }
    val irisReveal = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Warm up two frames so cold-start shader/texture upload doesn't eat Beat 1
        withFrameNanos { }
        withFrameNanos { }

        // Beat 1: Hero '?+' arrival + crisp '+' 90° snap (0 - 520ms)
        launch { introAlpha.animateTo(1f, tween(210, easing = FastOutSlowInEasing)) }
        launch {
            introScale.animateTo(
                1f,
                spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(50L)
            launch { haloAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
            launch { haloScale.animateTo(1.18f, tween(520, easing = LuxuryEaseOutQuint)) }
            launch {
                plusScale.animateTo(
                    1f,
                    spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
                )
            }
            launch {
                plusOffsetY.animateTo(
                    0f,
                    spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
                )
            }
            plusRotation.animateTo(
                0f,
                spring(dampingRatio = 0.60f, stiffness = 340f)
            )
        }

        // Beat 2: Smooth overlapping pull right, unmasking bold "Somou" behind '?+' (480 - 1160ms)
        delay(480L)
        launch {
            haloAlpha.animateTo(0.45f, tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = LuxuryEaseOutQuint)
            )
        }
        launch {
            delay(200L)
            launch { underlineAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
            underlineProgress.animateTo(1f, tween(460, easing = LuxuryEaseOutQuint))
        }

        // Beat 3: Playful confident lockup settle (1020 - 1540ms)
        delay(540L)
        launch {
            qBounceY.animateTo(-qHopPx, tween(120, easing = FastOutSlowInEasing))
            qBounceY.animateTo(
                0f,
                spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            plusScale.animateTo(1.18f, tween(120, easing = FastOutSlowInEasing))
            plusScale.animateTo(
                1f,
                spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            lockupPulse.animateTo(1.028f, tween(180, easing = FastOutSlowInEasing))
            lockupPulse.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        }
        launch {
            delay(240L)
            haloAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            underlineAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        }

        // Brief confident hold before iris wipe
        delay(500L)

        // Beat 4: Silky circular iris wipe bursting directly from the '?+' center (~600ms)
        onRevealStart()
        irisReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = SmoothIrisEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            },
        contentAlignment = Alignment.Center
    ) {
        // Pure crisp white stage matching the inverted official app icon
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SplashWhite)
        )

        // Whisper-soft warm orange ambient halo breathing behind the '?+' mark
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val irisFade = (1f - irisReveal.value * 2.4f).coerceIn(0f, 1f)
                    alpha = haloAlpha.value * irisFade
                }
        ) {
            val p = revealProgress.value
            val markCenterX = size.width / 2f + centerOffsetPx * p
            val center = Offset(markCenterX, size.height / 2f)
            val radius = (markHeightPx * 1.65f) * haloScale.value
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to BrandOrangeVibrant.copy(alpha = 0.16f),
                        0.55f to BrandOrangeVibrant.copy(alpha = 0.05f),
                        1.0f to Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        // Centered brand lockup — zero recompositions per frame!
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.graphicsLayer {
                val irisFade = (1f - irisReveal.value * 2.15f).coerceIn(0f, 1f)
                alpha = introAlpha.value * irisFade
                val s = introScale.value * lockupPulse.value * (1f + irisReveal.value * 0.065f)
                scaleX = s
                scaleY = s
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // "Somou" cleanly unmasked pixel-by-pixel right behind the moving '?+' mark
                Text(
                    text = "Somou",
                    style = wordStyle,
                    softWrap = false,
                    modifier = Modifier
                        .drawWithContent {
                            val p = revealProgress.value
                            val currentScale = heroScale + (1f - heroScale) * p
                            val markCenterX = markNaturalCenterX - centerOffsetPx * (1f - p)
                            val markLeftEdgeX = markCenterX - (markWidthPx * currentScale) / 2f
                            val wordTx = (1f - p) * slideWordPx
                            val clipRight = (markLeftEdgeX - wordTx).coerceIn(0f, size.width)
                            if (clipRight > 0.5f) {
                                clipRect(left = 0f, top = 0f, right = clipRight, bottom = size.height) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        }
                        .graphicsLayer {
                            val p = revealProgress.value
                            translationX = (1f - p) * slideWordPx
                            alpha = ((p - 0.05f) / 0.55f).coerceIn(0f, 1f)
                        }
                )

                Spacer(modifier = Modifier.width(gapDp))

                // Hero '?+' mark starts dead center, then pulls smoothly right into final lockup
                SomouQuestionPlusMark(
                    height = markHeightDp,
                    qColor = BrandOrangeVibrant,
                    plusColor = BrandInk,
                    plusScale = { plusScale.value },
                    plusRotation = { plusRotation.value },
                    qOffsetY = { qBounceY.value },
                    plusOffsetY = { plusOffsetY.value },
                    modifier = Modifier
                        .offset(y = (-1).dp)
                        .graphicsLayer {
                            val p = revealProgress.value
                            val s = heroScale + (1f - heroScale) * p
                            translationX = -centerOffsetPx * (1f - p)
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // Crisp minimalist orange accent sweep beneath the lockup
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 10.dp)
                    .width(with(density) { (wordWidthPx * 0.62f).toDp() })
                    .height(3.5.dp)
                    .graphicsLayer {
                        val irisFade = (1f - irisReveal.value * 2.4f).coerceIn(0f, 1f)
                        alpha = underlineAlpha.value * irisFade
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = underlineProgress.value
                    }
            ) {
                drawRoundRect(
                    color = BrandOrangeVibrant,
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
            }
        }

        // Silky circular iris wipe bursting directly from the '?+' center into the live app
        Canvas(modifier = Modifier.fillMaxSize()) {
            val iris = irisReveal.value
            if (iris > 0.001f) {
                val irisCenter = Offset(
                    x = size.width / 2f + centerOffsetPx,
                    y = size.height / 2f
                )
                val maxRadius = hypot(size.width, size.height) * 0.85f
                val eased = iris * iris
                drawCircle(
                    color = Color.Black,
                    radius = maxRadius * eased,
                    center = irisCenter,
                    blendMode = BlendMode.Clear
                )
            }
        }
    }
}
