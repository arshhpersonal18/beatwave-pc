package com.beatwave.music.desktop

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * Full-window player sheet for BeatWave PC.
 *
 * Drag-down dismiss has been intentionally removed per desktop UX direction:
 * press **Esc** to close (routed through `PlayerBack` first so lyrics/queue close before the sheet).
 */
@Composable
internal fun DesktopPlayerSheet(
    visible: Boolean,
    @Suppress("UNUSED_PARAMETER") onDismiss: () -> Unit,
    content: @Composable BoxScope.(windowWidth: Dp, windowHeight: Dp) -> Unit,
) {
    var mounted by remember { mutableStateOf(visible) }
    if (visible) mounted = true
    if (!mounted) return

    val reduceMotion = DesktopPlayerSettings.reduceAnimation.value
    val easeOut = remember { CubicBezierEasing(0.23f, 1f, 0.32f, 1f) }
    val easeExit = remember { CubicBezierEasing(0.32f, 0f, 0.67f, 0f) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val windowWidth = maxWidth
        val windowHeight = maxHeight
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val progress = remember { Animatable(0f) }

        LaunchedEffect(visible) {
            if (reduceMotion) {
                progress.snapTo(if (visible) 1f else 0f)
                if (!visible) mounted = false
                return@LaunchedEffect
            }
            if (visible) {
                progress.animateTo(1f, tween(SHEET_OPEN_MS, easing = easeOut))
            } else {
                progress.animateTo(0f, tween(SHEET_CLOSE_MS, easing = easeExit))
                mounted = false
            }
        }

        val p = progress.value.coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxSize()
                .background(BeatWaveTokens.BgPrimary)
                .graphicsLayer {
                    alpha = p
                    val scale = 0.965f + 0.035f * p
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - p) * (heightPx * 0.08f)
                },
        ) {
            content(windowWidth, windowHeight)
            // Looping animated 3D liquid-chrome BeatWave logo in top-left corner of expanded player
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BeatWaveAnimatedLogo(
                    modifier = Modifier.size(width = 36.dp, height = 26.dp),
                    animated = visible,
                )
                Text(
                    text = "BEATWAVE",
                    color = BeatWaveTokens.TextPrimary.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.6.sp,
                )
            }
        }
    }
}

private const val SHEET_OPEN_MS = 340
private const val SHEET_CLOSE_MS = 220
