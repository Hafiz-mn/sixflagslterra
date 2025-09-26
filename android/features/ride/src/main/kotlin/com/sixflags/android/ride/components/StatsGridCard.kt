package com.sixflags.android.ride.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.RideDetailStatGridItemHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TwoDp
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.ride.extensions.getIconRes
import com.sixflags.android.ride.extensions.getTag
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatValue
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN

@Composable
internal fun StatsGridCard(
    isParkHome: Boolean,
    modifier: Modifier = Modifier,
    span: Int,
    stats: ImmutableList<RideStatValue>,
    rideStatus: RideStatusUiModel,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = if (!isParkHome) NavigationBarHeight + SpacingXXXSmall else SpacingXXXSmall),
        verticalArrangement = Arrangement.spacedBy(TwoDp),
    ) {
        val chunks = stats.chunked(span)

        chunks.forEach { rowStats ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TwoDp),
            ) {
                rowStats.forEach {
                    StatsGridItem(
                        modifier = modifier.weight(ONE),
                        rideStatus = rideStatus,
                        value = it,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsGridItem(
    modifier: Modifier = Modifier,
    value: RideStatValue,
    rideStatus: RideStatusUiModel,
) {
    Card(
        modifier = modifier.let {
            value.type.getTag()?.let { tag -> it.tag(tag) } ?: it
        },
    ) {
        Column(
            modifier = modifier
                .padding(SpacingLarge)
                .height(RideDetailStatGridItemHeight),
        ) {
            Icon(
                painter = painterResource(value.type.getIconRes()),
                contentDescription = null,
                tint = if (rideStatus == OPEN || rideStatus == COMING_SOON) ColorPrimary else Tertiary,
            )

            HorizontalSpacer(weight = ONE)

            SixflagsText.H6(
                text = value.label.uppercase(),
            )

            VerticalSpacer(SpacingXXXSmall)

            SixflagsText.Button(
                text = value.value,
                textColor = if (rideStatus == OPEN || rideStatus == COMING_SOON) SecondaryDarkBlue else Tertiary,
            )
        }
    }
}
