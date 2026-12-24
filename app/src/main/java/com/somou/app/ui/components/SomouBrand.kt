package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.R
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BrandOrangeLight = Color(0xFFEB5E0B)
private val BrandOrangeDark = Color(0xFFFF6200)
private val SplashBlack = Color(0xFF050506)

private const val MARK_ASPECT = 0.6621f
private const val PLUS_PIVOT_X = 0.5000f
private const val PLUS_PIVOT_Y = 0.8321f

/**
 * Exact proprietary Somou? sculpted '?+' mark rendered from separate tintable layers
 * so the '?' and '+' remain razor-sharp and animate independently.
 */
@Composable
fun SomouQuestionPlusMark(
    height: Dp,
    qColor: Color,
    plusColor: Color,
    modifier: Modifier = Modifier,
    plusScale: Float = 1f,
    plusRotation: Float = 0f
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
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(PLUS_PIVOT_X, PLUS_PIVOT_Y)
                    scaleX = plusScale
                    scaleY = plusScale
                    rotationZ = plusRotation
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
    val qColor = if (colors.isDark) BrandOrangeDark else BrandOrangeLight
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
 * Cinematic ~2.1s launch splash inspired by iFood / McDonald's:
 * 1. Icon appears large & centered on pure black (#050506); the white '+' twists 90° into place.
 * 2. The '?+' mark pulls smoothly to the right while scaling into wordmark height,
 *    revealing bold white "Somou" behind it like a curtain pull.
 * 3. Holds the complete lockup briefly with a soft breathing pulse, then fades cleanly into the app.
 */
@Composable
fun SomouSplashOverlay(
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    var wordWidthPx by remember { mutableIntStateOf(0) }

    val introScale = remember { Animatable(0.86f) }
    val introAlpha = remember { Animatable(0f) }
    val plusRotation = remember { Animatable(-90f) }
    val plusPopScale = remember { Animatable(0.75f) }
    // 0f = icon centered alone, 1f = icon pulled right revealing "Somou"
    val revealProgress = remember { Animatable(0f) }
    val lockupPulse = remember { Animatable(1f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Beat 1: Hero icon entrance on pure black (0 - 520ms)
        launch { introAlpha.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
        launch {
            introScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(140L)
            plusPopScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            delay(140L)
            plusRotation.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }

        // Beat 2: Pause briefly, then pull '?+' right to reveal "Somou" (540 - 1160ms)
        delay(540L)
        revealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
        )

        // Beat 3: Soft confident hold pulse (1160 - 1780ms)
        lockupPulse.animateTo(1.035f, tween(210, easing = FastOutSlowInEasing))
        lockupPulse.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        delay(220L)

        // Beat 4: Seamless fade into the app (~2.1s total)
        overlayAlpha.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
        onFinished()
    }

    val p = revealProgress.value
    val wordShiftHalfPx = (wordWidthPx / 2f) * (1f - p)
    val markScale = 2.05f + (1f - 2.05f) * p

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(SplashBlack),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.graphicsLayer {
                alpha = introAlpha.value
                scaleX = introScale.value * lockupPulse.value
                scaleY = introScale.value * lockupPulse.value
            }
        ) {
            // Word "Somou" smoothly unmasked as the icon pulls right
            Box(
                modifier = Modifier
                    .clipToBounds()
                    .onSizeChanged { size ->
                        if (size.width > wordWidthPx) wordWidthPx = size.width
                    }
            ) {
                Text(
                    text = "Somou",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    letterSpacing = (-1.6).sp,
                    color = Color.White,
                    modifier = Modifier.graphicsLayer {
                        val slideDistance = with(density) { 42.dp.toPx() }
                        translationX = (1f - p) * slideDistance
                        alpha = ((p - 0.12f) / 0.65f).coerceIn(0f, 1f)
                    }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Hero '?+' mark starts dead center, then pulls smoothly into lockup position
            SomouQuestionPlusMark(
                height = 48.dp,
                qColor = BrandOrangeDark,
                plusColor = Color.White,
                plusScale = plusPopScale.value,
                plusRotation = plusRotation.value,
                modifier = Modifier
                    .offset(y = (-1).dp)
                    .graphicsLayer {
                        translationX = -wordShiftHalfPx
                        scaleX = markScale
                        scaleY = markScale
                    }
            )
        }
    }
}
