package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RideCard
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.theme.Dimens.RideCardMaxWidth
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent
import com.sixflags.kmp.home.presentation.parkhome.model.RideUiModel

@Composable
fun RidesCarousel(
    modifier: Modifier = Modifier,
    model: ParkHomeContent.RidesComponent,
    onViewRide: (rideId: Int) -> Unit,
    onGetDirections: (locationName: String, locationLat: Double, locationLong: Double, rideId: Int) -> Unit,
    reloadContent: () -> Unit,
    onSeeAllClick: () -> Unit,
) {
    ContentWidget(
        modifier = modifier,
        roundedTopCorners = model.isStartBlock,
        roundedBottomCorners = model.isEndBlock,
        titleText = model.title,
        captionText = model.caption,
        showSeeAll = model.showSeeAllCta,
        onSeeAllClicked = onSeeAllClick,
    ) { contentPadding ->
        if (model.errorMessage != null) {
            ErrorTooltip(
                modifier = Modifier.padding(contentPadding),
                text = model.errorMessage.orEmpty(),
                onRetry = reloadContent,
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(SpacingLarge),
            ) {
                if (model.inProgress) {
                    items(CAROUSEL_LOADING_ITEM_COUNT) {
                        LoadingCard(modifier = Modifier.width(RideCardMaxWidth))
                        HorizontalSpacer(SpacingXXXSmall)
                    }
                } else {
                    itemsIndexed(model.rides) { index, ride ->
                        RideCard(
                            ride = ride,
                            onViewRide = { onViewRide(ride.rideId) },
                            onGetDirections = {
                                onGetDirections(
                                    ride.name,
                                    ride.location.latitude,
                                    ride.location.longitude,
                                    ride.rideId,
                                )
                            },
                        )
                        if (index < model.rides.size - 1) {
                            HorizontalSpacer(SpacingXXXSmall)
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun RidesCarousel_Preview() {
    val ride = RideUiModel(
        rideId = 1,
        name = "Bugs Bunny National Park Water Tower",
        isFlashPassEligible = true,
        showDirectionsCta = true,
        rideTypeText = "Thrill ride",
        imageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1080x530.jpg",
        captionText = "4 min walk • 20-25 min wait",
        location = LocationUiModel(0.0, 0.0),
        sponsor = SponsorUiModel(
            caption = "Twix",
            logoUrl = "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
        ),
        isLive = true,
    )
    val content = ParkHomeContent.RidesComponent(
        isStartBlock = false,
        isEndBlock = false,
        inProgress = false,
        errorMessage = null,
        title = "Rides",
        caption = "From Mild to Wild",
        showSeeAllCta = true,
        rides = listOf(ride),
    )

    RidesCarousel(
        model = content,
        onViewRide = {},
        onGetDirections = { _, _, _, _ -> },
        reloadContent = {},
        onSeeAllClick = {},
    )
}
