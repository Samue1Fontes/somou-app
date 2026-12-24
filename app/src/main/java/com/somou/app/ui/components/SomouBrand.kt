package com.somou.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.somou.app.ui.theme.SomouThemeTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Signature Somou? brand wordmark.
 * Crisp extra-bold black "Somou" + vivid accent "?" honoring the app's core identity.
 */
@Composable
fun SomouWordmark(
    fontSize: TextUnit = 24.sp,
    accentQuestionColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val colors = SomouThemeTokens.colors
    val qColor = accentQuestionColor ?: if (colors.isDark) colors.accent else Color(0xFFFF5F00)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Text(
            text = "Somou",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = (-1.0).sp,
            color = colors.textPrimary
        )
        Text(
            text = "?",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            letterSpacing = (-0.5).sp,
            color = qColor
        )
    }
}

/**
 * Sleek, snappy 700ms brand launch animation overlaying the app on cold start.
 * Drops straight into the active screen with zero waiting friction.
 */
@Composable
fun SomouSplashOverlay(
    onFinished: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkScale = remember { Animatable(0.86f) }
    val questionBounce = remember { Animatable(-26f) }
    val dotScale = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            wordmarkAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        launch {
            wordmarkScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            delay(100L)
            questionBounce.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(180L)
            dotScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        delay(680L)
        overlayAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Minimal geometric "+" emblem with vibrant orange dot
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = wordmarkScale.value
                        scaleY = wordmarkScale.value
                        alpha = wordmarkAlpha.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 46.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.textPrimary)
                )
                Box(
                    modifier = Modifier
                        .size(width = 46.dp, height = 12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.textPrimary)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 6.dp, bottom = 6.dp)
                        .size(16.dp)
                        .graphicsLayer {
                            scaleX = dotScale.value
                            scaleY = dotScale.value
                        }
                        .clip(CircleShape)
                        .background(Color(0xFFFF5F00))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer {
                    scaleX = wordmarkScale.value
                    scaleY = wordmarkScale.value
                    alpha = wordmarkAlpha.value
                }
            ) {
                Text(
                    text = "Somou",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    letterSpacing = (-1.6).sp,
                    color = colors.textPrimary
                )
                Text(
                    text = "?",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 38.sp,
                    letterSpacing = (-0.8).sp,
                    color = Color(0xFFFF5F00),
                    modifier = Modifier.graphicsLayer {
                        translationY = questionBounce.value
                    }
                )
            }
        }
    }
}
