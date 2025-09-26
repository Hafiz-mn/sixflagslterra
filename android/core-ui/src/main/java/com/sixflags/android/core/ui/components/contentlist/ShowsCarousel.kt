package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sixflags.android.core.ui.components.ShowCard
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShowsComponent

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShowsCarousel(
    modifier: Modifier = Modifier,
    model: ShowsComponent,
    onViewShow: (showId: Int) -> Unit,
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
            CarouselWidget(
                pagerState = rememberPagerState {
                    if (model.inProgress) CAROUSEL_LOADING_ITEM_COUNT else model.shows.count()
                },
                pageCount = if (model.inProgress) CAROUSEL_LOADING_ITEM_COUNT else model.shows.count(),
            ) { pageIndex ->
                if (model.inProgress) {
                    LoadingCard()
                } else {
                    val show = model.shows[pageIndex]
                    ShowCard(show = show, onViewShow = onViewShow)
                }
            }
        }
    }
}
