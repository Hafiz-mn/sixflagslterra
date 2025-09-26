package com.sixflags.android.core.ui.components.loading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.ContentCardDefaultImageHeight
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal

@Composable
fun LoadingCard(
    modifier: Modifier = Modifier,
    imageHeight: Dp = ContentCardDefaultImageHeight,
) {
    val textShape = RoundedCornerShape(PERCENT_HALF)
    Card(
        elevation = ElevationDefault,
        modifier = modifier,
        shape = RoundedCornerShape(RadiusLarge),
        backgroundColor = ColorBackground,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .height(imageHeight)
                    .fillMaxWidth()
                    .shimmerBackground(),
            )
            VerticalSpacer(size = SpacingNormal)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_60)
                    .padding(start = SpacingLarge)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(textShape),
            )
            VerticalSpacer(size = SpacingNormal)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_80)
                    .padding(start = SpacingLarge)
                    .height(LoadingTitleTextHeight)
                    .shimmerBackground(textShape),
            )
            VerticalSpacer(size = SpacingNormal)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_50)
                    .padding(start = SpacingLarge)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(textShape),
            )
            VerticalSpacer(size = SpacingNormal)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(CenterHorizontally)
                    .padding(horizontal = SpacingLarge)
                    .height(ButtonHeight)
                    .shimmerBackground(textShape),
            )
            VerticalSpacer(size = SpacingNormal)
        }
    }
}
