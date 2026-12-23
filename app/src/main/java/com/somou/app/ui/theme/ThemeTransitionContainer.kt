package com.somou.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import com.somou.app.domain.model.SomouPaletteId

private const val CROSSFADE_DURATION_MS = 380
private val SmoothCrossfadeEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

/**
 * GPU-accelerated crossfade wrapper inspired by Gera Senha.
 * Transitions between any of the 15 palettes or Light/Dark modes in a single
 * recomposition pass without frame-by-frame color churn.
 */
@Composable
fun ThemeTransitionContainer(
    paletteId: SomouPaletteId,
    darkTheme: Boolean,
    content: @Composable (renderedPalette: SomouPaletteId, renderedDark: Boolean) -> Unit
) {
    val snapshotLayer = rememberGraphicsLayer()
    var renderedPalette by remember { mutableStateOf(paletteId) }
    var renderedDark by remember { mutableStateOf(darkTheme) }
    var capturePending by remember { mutableStateOf(false) }
    var isFading by remember { mutableStateOf(false) }
    val fadeAlpha = remember { Animatable(0f) }

    LaunchedEffect(paletteId, darkTheme) {
        if (paletteId == renderedPalette && darkTheme == renderedDark) return@LaunchedEffect

        snapshotLayer.alpha = 1f
        capturePending = true
        withFrameNanos { }

        renderedPalette = paletteId
        renderedDark = darkTheme
        isFading = true
        fadeAlpha.snapTo(1f)
        fadeAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = CROSSFADE_DURATION_MS,
                easing = SmoothCrossfadeEasing
            )
        )
        isFading = false
        snapshotLayer.alpha = 1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithContent {
                if (capturePending) {
                    snapshotLayer.alpha = 1f
                    snapshotLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    capturePending = false
                    drawContent()
                    drawLayer(snapshotLayer)
                } else {
                    drawContent()
                    if (isFading && fadeAlpha.value > 0.004f) {
                        snapshotLayer.alpha = fadeAlpha.value
                        drawLayer(snapshotLayer)
                    }
                }
            }
    ) {
        SomouTheme(
            paletteId = renderedPalette,
            darkTheme = renderedDark
        ) {
            content(renderedPalette, renderedDark)
        }
    }
}
