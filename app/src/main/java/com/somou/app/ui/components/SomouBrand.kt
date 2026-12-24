package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.R
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
 * Soft, minimalist, 60/120fps launch splash (~2.05s) aligned with the inverted white icon:
 * 1. The '?+' mark (orange '?' + black '+') arrives softly dead center on pure white (#FFFFFF).
 * 2. The black '+' rotates 90° and smoothly retracts into a crisp black circular dot '●'
 *    to complete the sculpted '?' (orange curve + black dot, matching the inverted icon).
 * 3. The '?' glides right and settles into lockup scale while bold black "Somou"
 *    fades gently upward beside it — zero overlap, zero clipping glitches.
 * 4. Brief confident hold, then a silky scale + crossfade directly into the live app.
 *
 * Every Animatable is read strictly inside graphicsLayer / Canvas (zero recompositions per frame).
 */
@Composable
fun SomouSplashOverlay(
    onRevealStart: () -> Unit,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // Lock splash wordmark proportions in dp -> sp so accessibility font scaling never breaks alignment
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

    val wordWidthPx = remember(textMeasurer, wordStyle) {
        textMeasurer.measure(text = "Somou", style = wordStyle).size.width.toFloat()
    }

    val gapDp = 4.dp
    val markHeightDp = 44.dp
    val gapPx = with(density) { gapDp.toPx() }
    val wordOffsetStartPx = with(density) { 8.dp.toPx() }
    val centerOffsetPx = (wordWidthPx + gapPx) / 2f
    val heroScale = 1.85f

    // Pure GPU-phase Animatables
    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.86f) }
    val plusRotation = remember { Animatable(0f) }
    val morphProgress = remember { Animatable(0f) }
    val dotPulseScale = remember { Animatable(1f) }
    val slideProgress = remember { Animatable(0f) }
    val wordAlpha = remember { Animatable(0f) }
    val wordOffsetY = remember { Animatable(wordOffsetStartPx) }
    val exitScale = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Let cold-start frames finish uploading textures before Beat 1 starts
        withFrameNanos { }
        withFrameNanos { }

        // Beat 1: Soft centered arrival of '?+' (0 - 380ms)
        launch { introAlpha.animateTo(1f, tween(260, easing = EaseOutQuart)) }
        launch { introScale.animateTo(1f, tween(420, easing = EaseOutQuart)) }

        // Beat 2: Black '+' rotates 90° and smoothly closes into a crisp black dot (340 - 900ms)
        delay(340L)
        launch { plusRotation.animateTo(90f, tween(440, easing = EaseInOutSoft)) }
        launch { morphProgress.animateTo(1f, tween(440, easing = EaseInOutSoft)) }
        launch {
            delay(360L)
            dotPulseScale.animateTo(1.16f, tween(120, easing = EaseOutQuart))
            dotPulseScale.animateTo(1f, tween(180, easing = EaseOutQuint))
        }

        // Beat 3: Smooth slide right + soft "Somou" rise into lockup (920 - 1500ms)
        delay(580L)
        launch { slideProgress.animateTo(1f, tween(560, easing = EaseOutQuint)) }
        launch {
            // Start word fade once '?' has cleared past the letter 'u' — zero collision
            delay(160L)
            launch { wordAlpha.animateTo(1f, tween(340, easing = EaseOutQuart)) }
            wordOffsetY.animateTo(0f, tween(400, easing = EaseOutQuint))
        }

        // Beat 4: Brief calm hold on complete "Somou?" lockup, then silky fade into the app (1500 - 2080ms)
        delay(800L)
        onRevealStart()
        launch { exitScale.animateTo(1.045f, tween(360, easing = EaseExitSoft)) }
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.graphicsLayer {
                alpha = introAlpha.value
                val s = introScale.value * exitScale.value
                scaleX = s
                scaleY = s
            }
        ) {
            Text(
                text = "Somou",
                style = wordStyle,
                softWrap = false,
                modifier = Modifier.graphicsLayer {
                    alpha = wordAlpha.value
                    translationY = wordOffsetY.value
                }
            )

            Spacer(modifier = Modifier.width(gapDp))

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
                        // Optically ground the '?' dot right on the "Somou" baseline
                        translationY = with(density) { (1.5f * p).dp.toPx() }
                    }
            ) {
                // Sculpted orange '?' upper curve (exact official asset)
                Image(
                    painter = painterResource(id = R.drawable.ic_somou_mark_q),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(BrandOrangeVibrant),
                    modifier = Modifier.fillMaxSize()
                )

                // Vector black '+' that smoothly rotates and closes into a crisp black circular dot.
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
    }
}
