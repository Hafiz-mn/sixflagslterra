package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.EventCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.EVENT_LIST_CARD_HEIGHT_RATIO
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_30
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.home.presentation.model.HomeContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsCarousel(
    modifier: Modifier = Modifier,
    model: HomeContent.EventsRow,
    isAwayFromPark: Boolean,
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    onViewEvent: (EventUiModel) -> Unit,
    openGamingHouse: () -> Unit,
    reloadContent: () -> Unit,
    onSeeAllClick: () -> Unit,
) {
    ContentWidget(
        modifier = modifier,
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        titleText = model.title,
        captionText = model.subtitle,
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
            CarouselWidget(
                pagerState = rememberPagerState {
                    if (model.inProgress) CAROUSEL_LOADING_ITEM_COUNT else model.events.count()
                },
                pageCount = if (model.inProgress) CAROUSEL_LOADING_ITEM_COUNT else model.events.count(),
            ) { pageIndex ->
                if (model.inProgress) {
                    LoadingEventCard()
                } else {
                    val event = model.events[pageIndex]
                    EventCard(
                        event = event,
                        isAwayFromPark = isAwayFromPark,
                        onEventClick = {
                            if (event.isGamingHouse) {
                                openGamingHouse()
                            } else {
                                onViewEvent(event)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingEventCard(
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(PERCENT_HALF)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(EVENT_LIST_CARD_HEIGHT_RATIO),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .shimmerBackground()
                .padding(SpacingLarge),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_30)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )

            VerticalSpacer(SpacingXXXSmall)

            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_80)
                    .height(LoadingTitleTextHeight)
                    .shimmerBackground(shape),
            )
        }
    }
}

@Preview
@Composable
private fun EventsCarousel_Preview() {
    val event = EventUiModel(
        id = 1,
        name = "Six Flags Great Adventure",
        thumbnailUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1080x530.jpg",
        url = "",
        date = "March 11-19",
        sponsor = SponsorUiModel(
            caption = "Produced by Twix",
            "https://staging-static.6flags.com/wp-content/uploads/2020/08/partner_Coke.png",
        ),
        isGamingHouse = true,
    )
    val content = ParkHomeContent.EventsComponent(
        isStartBlock = true,
        isEndBlock = false,
        errorMessage = null,
        title = stringResource(id = R.string.Home_EventsContent_Title),
        subtitle = stringResource(id = R.string.Home_EventsContent_Caption),
        inProgress = false,
        showSeeAllCta = true,
        events = listOf(event),
    )
    EventsCarousel(
        model = content,
        isAwayFromPark = false,
        onViewEvent = {},
        reloadContent = {},
        onSeeAllClick = {},
        openGamingHouse = {},
        isStartBlock = true,
        isEndBlock = false,
    )
}
