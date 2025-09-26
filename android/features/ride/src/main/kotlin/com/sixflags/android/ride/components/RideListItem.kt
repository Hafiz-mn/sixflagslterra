package com.sixflags.android.ride.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.ImageListItem
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.ride.presentation.model.RideUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN
import com.sixflags.kmp.utils.UiTags.RideList.RIDE_FLASH_PASS
import com.sixflags.kmp.utils.UiTags.RideList.RIDE_NAME
import com.sixflags.kmp.utils.UiTags.RideList.RIDE_WAIT_TIME

@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun RideListItem(
    modifier: Modifier = Modifier,
    ride: RideUiModel,
    onClick: () -> Unit,
) {
    ImageListItem(
        modifier = modifier,
        imageUrl = ride.thumbnailUrl,
        onClick = onClick,
        isGrayscale = ride.status != OPEN && ride.status != COMING_SOON,
    ) { innerModifier ->
        Column(modifier = innerModifier) {
            if (ride.status != OPEN) {
                RideStatusPill(
                    status = ride.status,
                )
                VerticalSpacer(SpacingXXXSmall)
            }
            if (ride.sponsor != null) {
                SponsorCard(
                    modifier = Modifier.padding(Zero),
                    sponsor = ride.sponsor!!,
                    arrangement = Arrangement.Start,
                    shouldShowDivider = false,
                )
            }
            SixflagsText.H5(
                modifier = modifier.tag(RIDE_NAME),
                text = ride.name,
                textSize = TextSizeLarge,
                textColor = if (ride.status == OPEN || ride.status == COMING_SOON) ColorPrimary else Tertiary,
            )
            ride.waitTime?.let { waitTime ->
                VerticalSpacer(SpacingXXXXSmall)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpacingXXXXXSmall),
                ) {
                    if (ride.isLive) {
                        SixflagsText.Caption(
                            modifier = Modifier
                                .clip(RoundedCornerShape(PERCENT_HALF))
                                .background(PrimaryRed)
                                .padding(horizontal = SpacingXXXXSmall, vertical = SpacingXXXXXSmall),
                            text = stringResource(id = R.string.Ride_Live_Label),
                            textColor = MaterialTheme.colors.onPrimary,
                            textSize = Dimens.TextSizeXXXSmall,
                        )
                    }

                    VerticalSpacer(SpacingXXXXSmall)
                    SixflagsText.Caption(
                        modifier = Modifier.tag(RIDE_WAIT_TIME),
                        text = waitTime,
                        textColor = Tertiary,
                    )
                }
            }

            if (ride.isFlashPassEligible && ride.status == OPEN) {
                VerticalSpacer(SpacingXXXXSmall)
                FlashPassLabel(
                    modifier = Modifier.tag(RIDE_FLASH_PASS),
                )
            }
        }
    }
}

@Preview
@Composable
private fun ParkListItem_Preview() {
    RideListItem(
        ride = RideUiModel(
            id = 1,
            name = "BATMAN The Ride",
            waitTime = "35-45 min wait",
            thumbnailUrl = "",
            isFeatured = false,
            isFlashPassEligible = true,
            type = RideTypeUiModel.KIDS,
            status = RideStatusUiModel.CLOSED,
            sponsor = SponsorUiModel(
                caption = "Produced by",
                logoUrl = "",
            ),
            isLive = true,
        ),
        onClick = {},
    )
}
