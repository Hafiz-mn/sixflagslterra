package com.sixflags.android.retail.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.TopStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.graphicsLayer
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.HeroBanner
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingButton
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PARALLAX_SCROLL_OFFSET
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_30
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.ShopDetailContentYOffset
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.retail.R
import com.sixflags.kmp.retail.presentation.model.ShopUiModel
import com.sixflags.kmp.retail.presentation.shopdetail.ShopDetailViewModel
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.ResetNavigationState
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.Retry
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailState
import com.sixflags.kmp.utils.UiTags.Common.CARD_THUMBNAIL_IMAGE
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.ShopDetail.SHOP_DESCRIPTION

@Composable
fun ShopDetailScreen(
    viewModel: ShopDetailViewModel,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()

    val darkStatusIcons by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    setStatusBarColors(isDarkIcons = darkStatusIcons)

    LaunchedEffect(state.shouldNavigateToWayFinding) {
        if (state.shouldNavigateToWayFinding) {
            viewModel.onViewAction(ResetNavigationState)
            navigateToMap()
        }
    }

    ShopDetailScreenContent(
        listState = listState,
        state = state,
        initiateWayFinding = { shop ->
            viewModel.onViewAction(
                InitiateWayFinding(
                    locationName = shop.name,
                    locationLat = shop.location.latitude,
                    locationLong = shop.location.longitude,
                    id = shop.id,
                ),
            )
        },
        navigateBack = navigateBack,
        retry = { viewModel.onViewAction(Retry) },
    )
}

@Composable
private fun ShopDetailScreenContent(
    listState: LazyListState,
    state: ShopDetailState,
    initiateWayFinding: (ShopUiModel) -> Unit,
    navigateBack: () -> Unit,
    retry: () -> Unit,
) {
    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > SCROLL_OFFSET || listState.firstVisibleItemIndex > ZERO
        }
    }

    Screen(
        modifier = Modifier.padding(bottom = NavigationBarHeight + SpacingLarge),
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = retry,
    ) {
        ShopDetailWidget(listState = listState, state = state)

        if (!state.inProgress && state.showWayFindingCTA) {
            WayFindingButton(
                onClick = {
                    if (state.shop != null) {
                        initiateWayFinding(state.shop!!)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(BottomCenter)
                    .padding(horizontal = SpacingLarge)
                    .tag(GET_DIRECTIONS_CTA),
            )
        }

        RoundedIconButton(
            modifier = Modifier
                .padding(
                    start = SpacingXSmall,
                    top = StatusBarHeight + SpacingNormal,
                )
                .align(TopStart),
            iconRes = R.drawable.ic_back,
            onClick = navigateBack,
            backgroundColor = if (showAltBackButton) ColorPrimary else White,
            iconTint = if (showAltBackButton) White else ColorPrimary,
        )
    }
}

@Composable
private fun ShopDetailWidget(
    listState: LazyListState,
    state: ShopDetailState,
) {
    val heroTranslation by remember {
        derivedStateOf {
            if (listState.layoutInfo.visibleItemsInfo.isNotEmpty() && listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset * PARALLAX_SCROLL_OFFSET
            } else {
                ZERO
            }
        }
    }

    LazyColumn(
        state = listState,
    ) {
        item {
            HeroBanner(
                isLoading = state.inProgress,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = heroTranslation
                    }
                    .tag(CARD_THUMBNAIL_IMAGE)
                    .height(Dimens.ShopDetailHeroHeight),
                bannerImageUrl = state.shop?.thumbnailUrl.orEmpty(),
            )
        }
        item {
            SheetContent(
                state = state,
                modifier = Modifier.offset(y = ShopDetailContentYOffset),
            )
        }
    }
}

@Composable
private fun SheetContent(
    modifier: Modifier = Modifier,
    state: ShopDetailState,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = RadiusLarge, topEnd = RadiusLarge))
            .background(White)
            .padding(
                top = SpacingLarge,
                bottom = SpacingNormal + BottomNavigationHeight,
            )
            .fillMaxSize(),
    ) {
        state.shop?.sponsor?.let {
            SponsorCard(
                modifier = Modifier.padding(bottom = SpacingNormal),
                sponsor = it,
                shouldAddBottomSpace = true,
            )
        }
        Column(modifier = Modifier.padding(start = SpacingLarge, end = SpacingLarge)) {
            AnimatedVisibility(
                visible = state.inProgress,
                exit = fadeOut(animationSpec = tween(0)),
            ) {
                LoadingContent()
            }
            AnimatedVisibility(
                visible = !state.inProgress,
                enter = fadeIn(),
            ) {
                ShopContent(state = state)
            }
            Filler()
        }
    }
}

@Composable
private fun ShopContent(
    state: ShopDetailState,
) {
    Column {
        SixflagsText.H4(
            text = state.shop?.name.orEmpty(),
            modifier = Modifier.tag(HEADER_TITLE),
        )
        VerticalSpacer(size = SpacingNormal)
        ColumnDivider()
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.Body(
            text = state.shop?.description.orEmpty(),
            modifier = Modifier.tag(SHOP_DESCRIPTION),
        )
    }
}

@Composable
private fun LoadingContent() {
    val shape = RoundedCornerShape(PERCENT_HALF)
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth(PERCENT_30)
                .height(LoadingCaptionTextHeight)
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
                .fillMaxWidth(PERCENT_80)
                .height(LoadingTitleTextHeight)
                .shimmerBackground(shape),
        )
    }
}

private const val SCROLL_OFFSET = 200
