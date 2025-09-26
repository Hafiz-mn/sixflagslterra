package com.sixflags.android.core.ui.modifiers

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import com.sixflags.android.core.ui.core.UiConstants.SHIMMER_TRANSITION_TARGET
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.theme.ShimmerColorLight
import com.sixflags.android.core.ui.theme.ShimmerColorMedium

fun Modifier.shimmerBackground(
    shape: Shape = RectangleShape,
    shimmerColors: List<Color> = listOf(
        ShimmerColorLight,
        ShimmerColorMedium,
    ),
): Modifier = composed {
    val transition = rememberInfiniteTransition()
    val translateAnimation by transition.animateFloat(
        initialValue = ZERO,
        targetValue = SHIMMER_TRANSITION_TARGET,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = ANIM_DURATION, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnimation, translateAnimation),
        end = Offset(translateAnimation + GRADIENT_OFFSET, translateAnimation + GRADIENT_OFFSET),
        tileMode = TileMode.Mirror,
    )
    return@composed this.then(background(brush = brush, shape = shape))
}

private const val ANIM_DURATION = 1500
private const val GRADIENT_OFFSET = 250F
