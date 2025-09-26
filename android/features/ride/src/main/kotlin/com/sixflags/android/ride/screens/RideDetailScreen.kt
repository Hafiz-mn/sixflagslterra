package com.sixflags.android.ride.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.AnimatedPullRefreshPill
import com.sixflags.android.core.ui.components.HeroBanner
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.LIST_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_40
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.share.ShareHelper
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.RideDetailContentYOffset
import com.sixflags.android.core.ui.theme.Dimens.RideDetailHeroHeight
import com.sixflags.android.core.ui.theme.Dimens.RideDetailScrollOffset
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TwoDp
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.core.ui.utils.PullRefreshScreen.RIDE_DETAILS
import com.sixflags.android.ride.components.InfoCard
import com.sixflags.android.ride.components.RideStatusPill
import com.sixflags.android.ride.components.StatsGridCard
import com.sixflags.android.ride.components.StatsListCard
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.ride.presentation.ridedetail.RideDetailViewModel
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.InitiateWayFinding
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Refresh
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.ResetNavigationState
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailAction.Retry
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.InfoComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsGridComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.StatsListComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent.TextComponent
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailState
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.CARD_THUMBNAIL_IMAGE
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_FACT

@OptIn(ExperimentalMaterialApi::class)
@Suppress("LongMethod")
@Composable
fun RideDetailScreen(
    viewModel: RideDetailViewModel,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    isParkHome: Boolean,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        onRefresh = { viewModel.onViewAction(Refresh) },
    )
    val scrollOffset = RideDetailScrollOffset.toPx()
    var shareTapped by remember { mutableStateOf(false) }

    val darkStatusAndActionIcons by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > scrollOffset || listState.firstVisibleItemIndex > ZERO
        }
    }

    setStatusBarColors(isDarkIcons = darkStatusAndActionIcons)

    LaunchedEffect(state.shouldNavigateToWayFinding) {
        if (state.shouldNavigateToWayFinding) {
            viewModel.onViewAction(ResetNavigationState)
            navigateToMap()
        }
    }

    ObserveLifecycleEvents(
        onResume = {
            shareTapped = false

            if (!(state.inProgress || state.isRefreshing)) {
                viewModel.onViewAction(Refresh)
            }
        },
    )

    ScreenScroller(listState = listState)
    Screen(
        modifier = Modifier.pullRefresh(pullRefreshState, enabled = !state.inProgress),
        backgroundColor = ColorPrimary,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        RideDetailScreenContent(
            state = state,
            listState = listState,
            initiateWayFinding = { name, location, id ->
                viewModel.onViewAction(
                    InitiateWayFinding(
                        locationName = name,
                        location = location,
                        id = id,
                    ),
                )
            },
            openWebPage = { url ->
                navigateToWebView(context, url)
            },
            isParkHome = isParkHome,
        )

        NavigationActionsWidget(
            modifier = Modifier
                .padding(
                    top = StatusBarHeight + SpacingNormal,
                    start = SpacingXSmall,
                    end = SpacingXSmall,
                )
                .align(Alignment.TopCenter),
            rideStatus = state.rideStatus,
            shareUrl = state.shareUrl,
            darkStatusAndActionIcons = darkStatusAndActionIcons,
            navigateBack = navigateBack,
            onShareClick = {
                if (!shareTapped) {
                    viewModel.sendRideShareIntentAnalyticsEvent()
                    context.startActivity(ShareHelper().createShareIntent(state.shareUrl))
                    shareTapped = true
                }
            },
        )

        AnimatedPullRefreshPill(
            listState = listState,
            isRefreshing = state.isRefreshing,
            pullRefreshState = pullRefreshState,
            screen = RIDE_DETAILS,
        )
    }
}

@Composable
private fun NavigationActionsWidget(
    modifier: Modifier = Modifier,
    rideStatus: RideStatusUiModel,
    shareUrl: String,
    darkStatusAndActionIcons: Boolean,
    navigateBack: () -> Unit,
    onShareClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = CenterVertically,
        horizontalArrangement = SpaceBetween,
    ) {
        RoundedIconButton(
            modifier = Modifier.tag(BACK_BUTTON),
            iconRes = R.drawable.ic_back,
            onClick = navigateBack,
            backgroundColor = if (darkStatusAndActionIcons) ColorPrimary else White,
            iconTint = if (darkStatusAndActionIcons) White else ColorPrimary,
        )
        if (rideStatus != OPEN) {
            AnimatedVisibility(
                visible = !darkStatusAndActionIcons,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                RideStatusPill(
                    status = rideStatus,
                )
            }
        }
        AnimatedVisibility(
            visible = !darkStatusAndActionIcons && shareUrl.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            RoundedIconButton(
                iconRes = R.drawable.ic_share,
                onClick = onShareClick,
                backgroundColor = White,
                iconTint = ColorPrimary,
            )
        }
    }
}

@Composable
private fun RideDetailScreenContent(
    state: RideDetailState,
    listState: LazyListState,
    initiateWayFinding: (String, LocationUiModel, Int) -> Unit,
    openWebPage: (String) -> Unit,
    isParkHome: Boolean,
) {
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(TwoDp),
    ) {
        when {
            state.inProgress -> loadingContentItems()
            else -> {
                items(state.detailsComponents) { component ->
                    when (component) {
                        is InfoComponent -> InfoCard(
                            info = component,
                            showDirectionsCta = state.showDirectionsCta,
                            initiateWayFinding = {
                                initiateWayFinding(
                                    component.name,
                                    component.location,
                                    component.id,
                                )
                            },
                            openWebPage = openWebPage,
                        )

                        is TextComponent -> TextCard(body = component.body)
                        is StatsListComponent -> StatsListCard(
                            stats = component.stats.toImmutableList(),
                            rideStatus = component.rideStatus,
                        )

                        is StatsGridComponent -> StatsGridCard(
                            isParkHome = isParkHome,
                            span = component.span,
                            stats = component.stats.toImmutableList(),
                            rideStatus = component.rideStatus,
                        )

                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun TextCard(
    modifier: Modifier = Modifier,
    body: String,
) {
    SixflagsText.H4(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = SpacingLarge,
                vertical = SpacingXXXXXLarge,
            )
            .tag(RIDE_FACT),
        text = body,
        textColor = MaterialTheme.colors.onPrimary,
        textAlign = TextAlign.Center,
    )
}

private fun LazyListScope.loadingContentItems() {
    item {
        Column(
            verticalArrangement = Arrangement.spacedBy(RideDetailContentYOffset),
        ) {
            HeroBanner(
                isLoading = true,
                modifier = Modifier
                    .tag(CARD_THUMBNAIL_IMAGE)
                    .height(RideDetailHeroHeight),
                bannerImageUrl = "",
            )

            LoadingHeaderContent()
        }
    }

    item { LoadingStatsContent() }
}

@Composable
private fun LoadingHeaderContent() {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val shape = RoundedCornerShape(PERCENT_HALF)
        Column(
            modifier = Modifier.padding(SpacingLarge),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(size = SpacingXXSmall)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_80)
                    .height(LoadingTitleTextHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(size = SpacingXXXSmall)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_60)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(size = SpacingXXXXXSmall)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_40)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(SpacingXXLarge)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ButtonHeight)
                    .shimmerBackground(shape),
            )
        }
    }
}

@Composable
private fun LoadingStatsContent() {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SpacingLarge),
        ) {
            repeat(LIST_LOADING_ITEM_COUNT) { index ->
                if (index != 0) {
                    Divider(modifier = Modifier.padding(vertical = SpacingLarge))
                }

                VerticalSpacer(SpacingLarge)

                Box(
                    modifier = Modifier
                        .fillMaxWidth(PERCENT_80)
                        .height(LoadingCaptionTextHeight)
                        .shimmerBackground(RoundedCornerShape(PERCENT_HALF)),
                )
                VerticalSpacer(SpacingXSmall)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(PERCENT_40)
                        .height(LoadingCaptionTextHeight)
                        .shimmerBackground(RoundedCornerShape(PERCENT_HALF)),
                )

                VerticalSpacer(SpacingLarge)
            }
        }
    }
}
