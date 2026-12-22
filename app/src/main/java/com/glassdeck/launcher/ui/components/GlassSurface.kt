package com.glassdeck.launcher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glassdeck.launcher.ui.theme.LocalGlassTokens

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    alphaMultiplier: Float = 1f,
    tintColor: Color = Color.White,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val tokens = LocalGlassTokens.current
    val hi = (tokens.frostAlpha * alphaMultiplier).coerceIn(0.05f, 0.55f)
    val lo = (tokens.frostAlpha * 0.42f * alphaMultiplier).coerceIn(0.02f, 0.35f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        tintColor.copy(alpha = hi),
                        tintColor.copy(alpha = lo)
                    ),
                    start = Offset.Zero,
                    end = Offset(600f, 600f)
                )
            )
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = (hi * 0.7f).coerceAtMost(0.28f)),
                        Color.Transparent
                    ),
                    center = Offset(120f, 40f),
                    radius = 520f
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.46f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.28f)
                    ),
                    start = Offset.Zero,
                    end = Offset(500f, 500f)
                ),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(percent = 50)
    val bgAlpha = if (selected) 0.30f else 0.13f
    val borderAlpha = if (selected) 0.55f else 0.26f

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = bgAlpha))
            .border(1.dp, Color.White.copy(alpha = borderAlpha), shape),
        content = content
    )
}

@Composable
fun AmbientGlassOrbs(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "orbs")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5538BDF8), Color.Transparent),
                center = Offset(w * (0.16f + drift * 0.08f), h * (0.14f + drift * 0.04f)),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * (0.16f + drift * 0.08f), h * (0.14f + drift * 0.04f))
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x50A855F7), Color.Transparent),
                center = Offset(w * (0.86f - drift * 0.06f), h * (0.34f + drift * 0.06f)),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(w * (0.86f - drift * 0.06f), h * (0.34f + drift * 0.06f))
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x4514B8A6), Color.Transparent),
                center = Offset(w * (0.48f + drift * 0.08f), h * (0.82f - drift * 0.05f)),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * (0.48f + drift * 0.08f), h * (0.82f - drift * 0.05f))
        )
    }
}
