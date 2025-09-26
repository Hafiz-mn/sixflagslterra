package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.RideCardHeight
import com.sixflags.android.core.ui.theme.Dimens.RideCardImageHeight
import com.sixflags.android.core.ui.theme.Dimens.RideCardMaxWidth
import com.sixflags.android.core.ui.theme.Dimens.RideCardTopRowHeight
import com.sixflags.android.core.ui.theme.Dimens.RideCardWithoutDirectionsCTAHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryRed
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.RideUiModel
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Home.RIDE_TITLE
import com.sixflags.kmp.utils.UiTags.Home.RIDE_TYPE
import com.sixflags.kmp.utils.UiTags.Home.RIDE_WAIT_TIME
import com.sixflags.kmp.utils.UiTags.Home.VIEW_RIDE_CTA

@Suppress("LongMethod")
@Composable
fun RideCard(
    ride: RideUiModel,
    onViewRide: (rideId: Int) -> Unit,
    onGetDirections: (ride: RideUiModel) -> Unit = {},
) {
    val cardHeight = if (ride.showDirectionsCta) {
        RideCardHeight
    } else {
        RideCardWithoutDirectionsCTAHeight
    }

    ContentCard(
        modifier = Modifier
            .width(RideCardMaxWidth)
            .height(cardHeight),
        imageUrl = ride.imageUrl,
        imageHeight = RideCardImageHeight,
        imageBottomCaption = {
            if (ride.sponsor != null) {
                SponsorCard(
                    modifier = Modifier
                        .padding(SpacingNormal)
                        .background(White),
                    sponsor = ride.sponsor!!,
                    shouldShowDivider = true,
                )
            }
        },
        contentBody = {
            Column(modifier = Modifier.padding(SpacingLarge)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = CenterVertically,
                    modifier = Modifier
                        .height(RideCardTopRowHeight)
                        .fillMaxWidth(),
                ) {
                    SixflagsText.BodySemiBold(
                        modifier = Modifier.tag(RIDE_TYPE),
                        text = ride.rideTypeText,
                        maxLines = 1,
                        textSize = TextSizeSmall,
                    )
                    if (ride.isFlashPassEligible) {
                        FlashPassLabel()
                    }
                }
                VerticalSpacer(SpacingXXSmall)
                SixflagsText.H5(
                    modifier = Modifier.tag(RIDE_TITLE),
                    text = ride.name,
                    maxLines = 2,
                )

                ride.captionText?.let { captionText ->
                    VerticalSpacer(SpacingXXXSmall)
                    Row(
                        verticalAlignment = CenterVertically,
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
                        SixflagsText.H6(
                            modifier = Modifier.tag(RIDE_WAIT_TIME),
                            text = captionText,
                            textColor = Tertiary,
                            textSize = TextSizeSmall,
                        )
                    }
                }

                VerticalSpacer(SpacingXXXSmall)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = BottomCenter,
                ) {
                    Column {
                        SixflagsButton.Primary(
                            text = stringResource(id = R.string.Home_RidesCTA_ViewRide),
                            onClick = { onViewRide(ride.rideId) },
                            modifier = Modifier
                                .fillMaxSize()
                                .tag(VIEW_RIDE_CTA),
                        )
                        if (ride.showDirectionsCta) {
                            VerticalSpacer(SpacingXXXSmall)
                            WayFindingButton(
                                onClick = { onGetDirections(ride) },
                                modifier = Modifier.tag(GET_DIRECTIONS_CTA),
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun FlashPassLabel() {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(TertiaryRed)
            .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_flash_pass_benefit),
            contentDescription = null,
        )
        HorizontalSpacer(SpacingXXXXSmall)
        SixflagsText.BodySemiBold(
            text = stringResource(id = R.string.Home_RidesFlashPass_Label),
            textSize = TextSizeSmall,
            textColor = PrimaryRed,
        )
    }
}

@Preview
@Composable
private fun RideCard_Preview() {
    val ride = RideUiModel(
        rideId = 1,
        name = "Bugs Bunny National Park Water Tower",
        isFlashPassEligible = true,
        showDirectionsCta = true,
        rideTypeText = "Thrill ride",
        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1080x530.jpg",
        captionText = "20-25 min wait",
        location = LocationUiModel(0.0, 0.0),
        sponsor = SponsorUiModel(
            caption = "Twix",
            logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
        ),
        isLive = true,
    )

    RideCard(ride = ride, onViewRide = {}, onGetDirections = {})
}
