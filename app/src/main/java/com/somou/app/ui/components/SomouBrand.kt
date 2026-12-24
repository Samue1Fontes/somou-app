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
 * Proprietary Somou? symbol: sculpted orange '?' whose lower dot is a crisp '+'.
 * Drawn as pure vector geometry so it stays razor-sharp at every size and density.
 */
@Composable
fun SomouQuestionPlusMark(
    size: Dp,
    qColor: Color,
    plusColor: Color,
    modifier: Modifier = Modifier,
    qOffsetY: Float = 0f,
    plusScale: Float = 1f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun px(v: Float) = v * w / 1000f
        fun py(v: Float) = v * h / 1000f

        val strokeWidth = px(134f)
        val hookPath = Path().apply {
            moveTo(px(300f), py(312f) + qOffsetY)
            cubicTo(
                px(300f), py(130f) + qOffsetY,
                px(700f), py(130f) + qOffsetY,
                px(700f), py(312f) + qOffsetY
            )
            cubicTo(
                px(700f), py(445f) + qOffsetY,
                px(500f), py(452f) + qOffsetY,
                px(500f), py(555f) + qOffsetY
            )
            lineTo(px(500f), py(585f) + qOffsetY)
        }
        drawPath(
            path = hookPath,
            color = qColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Crisp '+' replacing the dot of '?'
        val cx = px(500f)
        val cy = py(815f)
        val arm = px(225f) * plusScale
        val thick = px(88f) * plusScale
        val radius = px(22f) * plusScale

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
 * Sleek, snappy launch splash (~650ms) featuring the approved White + Orange ? + Black + identity.
 */
@Composable
fun SomouSplashOverlay(
    onFinished: () -> Unit
) {
    val wordAlpha = remember { Animatable(0f) }
    val wordScale = remember { Animatable(0.88f) }
    val qBounce = remember { Animatable(-28f) }
    val plusScale = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch { wordAlpha.animateTo(1f, tween(200, easing = FastOutSlowInEasing)) }
        launch {
            wordScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            delay(80L)
            qBounce.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(170L)
            plusScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        delay(620L)
        overlayAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                alpha = wordAlpha.value
                scaleX = wordScale.value
                scaleY = wordScale.value
            }
        ) {
            Text(
                text = "Somou",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = 42.sp,
                letterSpacing = (-1.6).sp,
                color = BrandInk
            )
            Spacer(modifier = Modifier.width(1.dp))
            SomouQuestionPlusMark(
                size = 42.dp,
                qColor = BrandOrangeLight,
                plusColor = BrandInk,
                qOffsetY = qBounce.value,
                plusScale = plusScale.value,
                modifier = Modifier.offset(y = (-1).dp)
            )
        }
    }
}
