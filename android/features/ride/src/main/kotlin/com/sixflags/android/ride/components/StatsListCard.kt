package com.sixflags.android.ride.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.ride.extensions.getIconRes
import com.sixflags.android.ride.extensions.getTag
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatValue
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_DETAILS_ITEM

@Composable
internal fun StatsListCard(
    modifier: Modifier = Modifier,
    stats: ImmutableList<RideStatValue>,
    rideStatus: RideStatusUiModel,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SpacingLarge),
        ) {
            stats.forEachIndexed { index, value ->
                if (index != 0) {
                    Divider(modifier = Modifier.padding(vertical = SpacingXXLarge))
                }
                StatsListItem(
                    value = value,
                    rideStatus = rideStatus,
                )
            }
        }
    }
}

@Composable
private fun StatsListItem(
    modifier: Modifier = Modifier,
    value: RideStatValue,
    rideStatus: RideStatusUiModel,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tag(RIDE_DETAILS_ITEM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(value.type.getIconRes()),
            contentDescription = null,
            tint = if (rideStatus == OPEN || rideStatus == COMING_SOON) ColorPrimary else Tertiary,
        )

        HorizontalSpacer(SpacingXXXSmall)

        Column(
            modifier = modifier.weight(ONE)
                .let {
                    value.type.getTag()?.let { tag -> it.tag(tag) } ?: it
                },
        ) {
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
