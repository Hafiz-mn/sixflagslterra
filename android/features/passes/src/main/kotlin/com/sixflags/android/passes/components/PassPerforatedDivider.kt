package com.sixflags.android.passes.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.TertiaryLight

/**
 * @param includeEdgePerforation if true, the composable will render a small white semi circle
 *                               at the start and end of the divider
 */
@Composable
fun PassPerforatedDivider(
    modifier: Modifier = Modifier,
    includeEdgePerforation: Boolean,
    perforationColor: Color = TertiaryLight,
    dotColor: Color = TertiaryLight,
) {
    val edgeRadius = Dimens.SpacingXXXSmall.toPx()
    val dotSize = Dimens.OneDp.toPx()
    VerticalSpacer(size = SpacingLarge)
    Row(modifier = modifier.fillMaxWidth().background(White)) {
        Canvas(modifier = Modifier.fillMaxWidth().background(White)) {
            val totalSpace = size.width - edgeRadius
            val dotCount = totalSpace / (dotSize * DOT_SPACE_MULTIPLIER) + 1
            for (dotIndex in 0..dotCount.toInt()) {
                drawCircle(
                    color = dotColor.copy(alpha = PERCENT_50),
                    radius = dotSize,
                    center = center.copy(x = ZERO + ((dotSize * DOT_SPACE_MULTIPLIER) * dotIndex)),
                )
            }
            if (includeEdgePerforation) {
                drawCircle(
                    color = perforationColor,
                    radius = edgeRadius,
                    center = center.copy(x = ZERO),
                )
                drawCircle(
                    color = perforationColor,
                    radius = edgeRadius,
                    center = center.copy(x = size.width),
                )
            }
        }
    }
}

private const val DOT_SPACE_MULTIPLIER = 6

@Preview
@Composable
private fun PassDivider_Preview() {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(White)
            .height(100.dp),
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        PassPerforatedDivider(includeEdgePerforation = false)
        Spacer(modifier = Modifier.height(20.dp))
        PassPerforatedDivider(includeEdgePerforation = true)
    }
}
