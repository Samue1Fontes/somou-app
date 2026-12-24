package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BrandOrangeLight = Color(0xFFEB5E0B)
private val BrandOrangeDark = Color(0xFFF07224)
private val BrandInk = Color(0xFF111114)

/**
 * Proprietary Somou? symbol: bold sculptural orange '?' whose lower dot is a crisp '+'.
 * Drawn in pure vector geometry so it stays razor-sharp at every density and animates smoothly.
 */
@Composable
fun SomouQuestionPlusMark(
    size: Dp,
    qColor: Color,
    plusColor: Color,
    modifier: Modifier = Modifier,
    qOffsetY: Float = 0f,
    plusScale: Float = 1f,
    plusRotation: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun px(v: Float) = v * w / 1000f
        fun py(v: Float) = v * h / 1000f

        val strokeWidth = px(146f)
        val hookPath = Path().apply {
            moveTo(px(292f), py(316f) + qOffsetY)
            cubicTo(
                px(292f), py(122f) + qOffsetY,
                px(708f), py(122f) + qOffsetY,
                px(708f), py(316f) + qOffsetY
            )
            cubicTo(
                px(708f), py(452f) + qOffsetY,
                px(500f), py(458f) + qOffsetY,
                px(500f), py(562f) + qOffsetY
            )
            lineTo(px(500f), py(590f) + qOffsetY)
        }
        drawPath(
            path = hookPath,
            color = qColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        val cx = px(500f)
        val cy = py(822f)
        val arm = px(242f) * plusScale
        val thick = px(98f) * plusScale
        val radius = px(26f) * plusScale

        rotate(degrees = plusRotation, pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = plusColor,
                topLeft = Offset(cx - thick / 2f, cy - arm / 2f),
                size = Size(thick, arm),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawRoundRect(
                color = plusColor,
                topLeft = Offset(cx - arm / 2f, cy - thick / 2f),
                size = Size(arm, thick),
                cornerRadius = CornerRadius(radius, radius)
            )
        }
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
    val markSize = (fontSize.value * 0.96f).dp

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
        Spacer(modifier = Modifier.width(1.dp))
        SomouQuestionPlusMark(
            size = markSize,
            qColor = qColor,
            plusColor = plusColor,
            modifier = Modifier.offset(y = (-0.5).dp)
        )
    }
}

/**
 * Cinematic brand launch animation (~1.05s) matching the deep-black launcher icon seamlessly:
 * 1. Orange '?' drops in with an elastic spring settle.
 * 2. White '+' pops beneath it with a playful 90-degree twist.
 * 3. Crisp white 'Somou' reveals beside the mark forming the full signature lockup.
 */
@Composable
fun SomouSplashOverlay(
    onFinished: () -> Unit
) {
    val qOffsetY = remember { Animatable(-70f) }
    val qScale = remember { Animatable(0.7f) }
    val plusScale = remember { Animatable(0f) }
    val plusRotation = remember { Animatable(-90f) }
    val wordAlpha = remember { Animatable(0f) }
    val wordOffsetX = remember { Animatable(24f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            qOffsetY.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            qScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            delay(140L)
            plusScale.animateTo(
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
        launch {
            delay(280L)
            wordAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            delay(280L)
            wordOffsetX.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        delay(920L)
        overlayAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(BrandInk),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Somou",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = 44.sp,
                letterSpacing = (-1.6).sp,
                color = Color.White,
                modifier = Modifier.graphicsLayer {
                    alpha = wordAlpha.value
                    translationX = wordOffsetX.value
                }
            )
            Spacer(modifier = Modifier.width(2.dp))
            SomouQuestionPlusMark(
                size = 46.dp,
                qColor = BrandOrangeDark,
                plusColor = Color.White,
                qOffsetY = qOffsetY.value,
                plusScale = plusScale.value,
                plusRotation = plusRotation.value,
                modifier = Modifier
                    .offset(y = (-1).dp)
                    .graphicsLayer {
                        scaleX = qScale.value
                        scaleY = qScale.value
                    }
            )
        }
    }
}
