package com.sixflags.android.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ContentAlpha
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.sixflags.android.core.ui.extensions.scrollPosition
import com.sixflags.android.core.ui.theme.Dimens.IndicatorSeparationWidth
import com.sixflags.android.core.ui.theme.Dimens.IndicatorSize
import com.sixflags.android.core.ui.theme.Dimens.RadiusMedium
import com.sixflags.android.core.ui.theme.Dimens.RadiusXSmall
import com.sixflags.android.core.ui.theme.SixFlagsLightPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SixFlagsHorizontalPagerIndicator(
    indicatorCount: Int,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    activeColor: Color = SixFlagsLightPalette.primary,
    inactiveColor: Color = activeColor.copy(ContentAlpha.disabled),
    indicatorWidth: Dp = IndicatorSize,
    indicatorHeight: Dp = indicatorWidth,
    spacing: Dp = IndicatorSeparationWidth,
    indicatorShape: Shape = RoundedCornerShape(RadiusMedium),
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val indicatorModifier = Modifier
                .size(width = indicatorWidth, height = indicatorHeight)
                .border(BorderStroke(RadiusXSmall, inactiveColor), indicatorShape)

            repeat(indicatorCount) {
                Box(indicatorModifier)
            }
        }

        Box(
            Modifier
                .offset {
                    val scrollPosition = pagerState.scrollPosition(indicatorCount)
                    IntOffset(
                        x = ((spacing.toPx() + indicatorWidth.toPx()) * scrollPosition).toInt(),
                        y = 0,
                    )
                }
                .size(width = indicatorWidth, height = indicatorHeight)
                .background(
                    color = activeColor,
                    shape = indicatorShape,
                ),
        )
    }
}
