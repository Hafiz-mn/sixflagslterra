package com.sixflags.android.show.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.HeroBanner
import com.sixflags.android.core.ui.components.IconText
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.TextPill
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingButton
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_20
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toPx
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.share.ShareHelper
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingPillHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.ShowDetailContentBottomPadding
import com.sixflags.android.core.ui.theme.Dimens.ShowDetailHeroHeight
import com.sixflags.android.core.ui.theme.Dimens.ShowDetailScrollOffset
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.PastelNavy
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.show.R
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.show.presentation.showdetail.ShowDetailViewModel
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.InitiateWayFinding
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.ResetNavigationState
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailAction.Retry
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailState
import com.sixflags.kmp.show.presentation.showdetail.model.ShowDetailUiModel
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.ShowDetail.SHOW_DATE_RANGE
import com.sixflags.kmp.utils.UiTags.ShowDetail.SHOW_DESCRIPTION
import com.sixflags.kmp.utils.UiTags.ShowDetail.SHOW_TYPE
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_LOCATION

@Suppress("LongMethod")
@Composable
fun ShowDetailScreen(
    viewModel: ShowDetailViewModel,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val scrollOffset = ShowDetailScrollOffset.toPx()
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
        },
    )

    Screen(
        modifier = Modifier.padding(bottom = NavigationBarHeight + SpacingLarge),
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        ShowDetailScreenContent(
            state = state,
            listState = listState,
        )

        if (state.isDirectionsEnabled && state.showDetailContent != null) {
            DirectionsButton(
                modifier = Modifier.align(Alignment.BottomCenter),
                detailContent = state.showDetailContent!!,
                initiateWayFinding = { name, location, id ->
                    viewModel.onViewAction(
                        InitiateWayFinding(
                            locationName = name,
                            location = location,
                            id = id,
                        ),
                    )
                },
            )
        }

        BackButton(
            modifier = Modifier
                .padding(
                    start = SpacingXSmall,
                    top = StatusBarHeight + SpacingNormal,
                )
                .tag(BACK_BUTTON)
                .align(Alignment.TopStart),
            darkButton = darkStatusAndActionIcons,
            navigateBack = navigateBack,
        )

        ShareButton(
            modifier = Modifier
                .padding(
                    end = SpacingXSmall,
                    top = StatusBarHeight + SpacingNormal,
                )
                .align(TopEnd),
            isVisible = !darkStatusAndActionIcons && state.shareUrl.isNotEmpty(),
            onClick = {
                if (!shareTapped) {
                    context.startActivity(ShareHelper().createShareIntent(state.shareUrl))
                    shareTapped = true
                }
            },
        )
    }
}

@Composable
private fun BackButton(
    modifier: Modifier,
    darkButton: Boolean,
    navigateBack: () -> Unit,
) {
    RoundedIconButton(
        modifier = modifier,
        iconRes = R.drawable.ic_back,
        onClick = navigateBack,
        backgroundColor = if (darkButton) ColorPrimary else White,
        iconTint = if (darkButton) White else ColorPrimary,
    )
}

@Composable
private fun ShareButton(
    modifier: Modifier,
    isVisible: Boolean,
    onClick: () -> Unit,
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        RoundedIconButton(
            iconRes = R.drawable.ic_share,
            onClick = onClick,
            backgroundColor = White,
            iconTint = ColorPrimary,
        )
    }
}

@Composable
private fun DirectionsButton(
    modifier: Modifier,
    detailContent: ShowDetailUiModel,
    initiateWayFinding: (String, LocationUiModel, Int) -> Unit,
) {
    Box(
        modifier = modifier
            .padding(
                start = SpacingLarge,
                end = SpacingLarge,
            )
            .tag(GET_DIRECTIONS_CTA),
    ) {
        WayFindingButton {
            detailContent.location?.let { location ->
                initiateWayFinding(detailContent.name, location, detailContent.id)
            }
        }
    }
}

@Composable
private fun ShowDetailScreenContent(
    state: ShowDetailState,
    listState: LazyListState,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = StatusBarHeight + ShowDetailContentBottomPadding),
    ) {
        when {
            state.inProgress -> loadingContentItems()
            state.showDetailContent != null -> detailContentItems(
                detailContent = state.showDetailContent!!,
            )
        }
    }
}

@Suppress("LongMethod")
private fun LazyListScope.detailContentItems(
    detailContent: ShowDetailUiModel,
) {
    item {
        HeroImage(
            imageUrl = detailContent.imageUrl,
        )
    }

    if (detailContent.sponsor != null) {
        item {
            SponsorCard(
                modifier = Modifier.padding(bottom = SpacingNormal),
                sponsor = detailContent.sponsor!!,
                shouldAddBottomSpace = true,
            )
        }
    }

    item {
        TextPill(
            modifier = Modifier
                .padding(horizontal = SpacingLarge)
                .tag(SHOW_TYPE),
            text = detailContent.type,
            backgroundColor = PastelNavy,
        )
    }

    item {
        VerticalSpacer(SpacingXSmall)
        SixflagsText.H4(
            modifier = Modifier
                .padding(horizontal = SpacingLarge)
                .tag(HEADER_TITLE),
            text = detailContent.name,
        )
    }

    detailContent.date?.let { date ->
        item {
            VerticalSpacer(SpacingXSmall)
            SixflagsText.S5(
                modifier = Modifier
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_DATE_RANGE),
                text = date,
            )
        }
    }

    detailContent.locationInPark?.let { location ->
        item {
            VerticalSpacer(SpacingNormal)
            IconText(
                modifier = Modifier
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_LOCATION),
                iconRes = R.drawable.ic_location,
                text = location,
            )
        }
    }

    detailContent.description?.let { description ->
        item {
            Divider(
                modifier = Modifier.padding(
                    horizontal = SpacingLarge,
                    vertical = SpacingXXLarge,
                ),
                color = Black.copy(alpha = ALPHA_20),
            )

            SixflagsText.BodySemiBold(
                modifier = Modifier
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_DESCRIPTION),
                text = description,
            )
        }
    }
}

private fun LazyListScope.loadingContentItems() {
    val shape = RoundedCornerShape(PERCENT_HALF)

    item {
        Box(
            modifier = Modifier
                .height(ShowDetailHeroHeight)
                .shimmerBackground(),
        ) {
            ContentWrapper(
                modifier = Modifier.align(Alignment.BottomCenter),
                roundedTopCorners = true,
            )
        }
    }

    item {
        Column(
            modifier = Modifier.padding(horizontal = SpacingLarge),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_20)
                    .height(LoadingPillHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(size = SpacingLarge)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_80)
                    .height(LoadingTitleTextHeight)
                    .shimmerBackground(shape),
            )
            VerticalSpacer(size = SpacingLarge)
            Box(
                modifier = Modifier
                    .fillMaxWidth(PERCENT_60)
                    .height(LoadingCaptionTextHeight)
                    .shimmerBackground(shape),
            )
        }
    }
}

@Composable
private fun HeroImage(
    modifier: Modifier = Modifier,
    imageUrl: String,
) {
    Box(modifier = modifier) {
        HeroBanner(
            isLoading = false,
            modifier = Modifier.height(ShowDetailHeroHeight),
            bannerImageUrl = imageUrl,
        )

        ContentWrapper(
            modifier = Modifier.align(Alignment.BottomCenter),
            roundedTopCorners = true,
        )
    }
}
