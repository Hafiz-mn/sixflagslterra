package com.sixflags.android.core.ui.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Dp.toPx(): Float = LocalDensity.current.run { this@toPx.toPx() }

@Composable
fun Float.toDp(): Dp = LocalDensity.current.run { this@toDp.toDp() }

@Composable
fun Int.toDp(): Dp = this.toFloat().toDp()

/**
 * Returns the [Dp] measurement from the bottom of the screen until the [topOffset].
 */
@Composable
fun heightFromBottomOfScreen(topOffset: Float): Dp {
    // Insets are not accounted for when calling [LocalConfiguration.current.screenHeightDp] so these
    // need to be retrieved and added, given the root screen is drawn behind these insets.
    return LocalConfiguration.current.screenHeightDp.dp - topOffset.toDp() + NavigationBarHeight + StatusBarHeight
}
