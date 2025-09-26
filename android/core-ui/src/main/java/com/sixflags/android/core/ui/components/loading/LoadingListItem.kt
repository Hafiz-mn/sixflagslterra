package com.sixflags.android.core.ui.components.loading

import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.Dimens.IconXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall

@Composable
fun LoadingListItem(
    modifier: Modifier = Modifier,
) {
    val textShape = RoundedCornerShape(PERCENT_HALF)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingNormal),
    ) {
        Box(
            modifier = Modifier
                .size(IconXXXLarge)
                .shimmerBackground(RoundedCornerShape(RadiusLarge)),
        )
        HorizontalSpacer(size = SpacingXSmall)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Center,
        ) {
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
        }
    }
}
