package com.sixflags.android.retail.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ContentCard
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingPill
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_85
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.retail.R
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.retail.presentation.model.ShopUiModel
import com.sixflags.kmp.retail.presentation.shoplist.ShopListViewModel
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.ResetNavigationState
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.Retry
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListState
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.ShopList.FEATURED_PILL
import com.sixflags.kmp.utils.UiTags.ShopList.RETAIL_CARD
import com.sixflags.kmp.utils.UiTags.ShopList.SHOP_BUTTON
import com.sixflags.kmp.utils.UiTags.ShopList.SHOP_NAME_LABEL
import com.sixflags.kmp.utils.UiTags.ShopList.VIEW_DETAILS_CTA

@Composable
fun ShopListScreen(
    viewModel: ShopListViewModel,
    navigateToShop: (Int) -> Unit,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)

    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()

    LaunchedEffect(state.shouldNavigateToWayFinding) {
        if (state.shouldNavigateToWayFinding) {
            viewModel.onViewAction(ResetNavigationState)
            navigateToMap()
        }
    }

    ScreenScroller(listState = listState)
    Screen(
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        ShopListScreenContent(
            state = state,
            listState = listState,
            navigateToShop = navigateToShop,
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
            openMerchStore = {
                navigateToWebView(context, state.merchStoreUrl)
            },
            navigateBack = navigateBack,
        )
    }
}

@Composable
private fun ShopListScreenContent(
    state: ShopListState,
    listState: LazyListState,
    navigateToShop: (Int) -> Unit,
    initiateWayFinding: (ShopUiModel) -> Unit,
    openMerchStore: () -> Unit,
    navigateBack: () -> Unit,
) {
    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > SCROLL_OFFSET || listState.firstVisibleItemIndex > ZERO
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.padding(top = StatusBarHeight + SpacingNormal),
    ) {
        item {
            ToolbarWidget(
                navigateBack = navigateBack,
                modifier = Modifier.padding(start = SpacingXSmall, end = SpacingLarge),
                openMerchStore = openMerchStore,
            )
        }

        if (state.inProgress && state.shops.isEmpty()) {
            LoadingContent()
        } else {
            ShopListContent(
                titleText = state.titleText,
                shops = state.shops,
                navigateToShop = navigateToShop,
                initiateWayFinding = initiateWayFinding,
            )
        }
    }

    AnimatedVisibility(
        visible = showAltBackButton,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut() + scaleOut(),
    ) {
        RoundedIconButton(
            modifier = Modifier
                .padding(start = SpacingLarge, top = SpacingXXXLarge)
                .tag(BACK_BUTTON),
            iconRes = R.drawable.ic_back,
            backgroundColor = ColorPrimary,
            iconTint = White,
            onClick = navigateBack,
        )
    }
}

@Composable
private fun ToolbarWidget(
    modifier: Modifier = Modifier,
    openMerchStore: () -> Unit,
    navigateBack: () -> Unit,
) {
    Row(
        horizontalArrangement = SpaceBetween,
        verticalAlignment = CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        RoundedIconButton(
            backgroundColor = White,
            iconRes = R.drawable.ic_back,
            iconTint = PrimaryNavyBlue,
            onClick = navigateBack,
            modifier = Modifier.tag(BACK_BUTTON),
        )
        PillButton(
            backgroundColor = PrimaryNavyBlue,
            onClick = openMerchStore,
            modifier = Modifier.tag(SHOP_BUTTON),
        ) {
            Row(verticalAlignment = CenterVertically) {
                SixflagsText.Pill(
                    text = stringResource(id = R.string.Retail_Shop_Label),
                    textSize = TextSizeSmall,
                    textColor = White,
                )
                HorizontalSpacer(SpacingXXXSmall)
                Icon(
                    painter = painterResource(id = R.drawable.ic_external_link),
                    tint = White,
                    contentDescription = null,
                )
            }
        }
    }
}

@Composable
private fun ShopCard(
    modifier: Modifier = Modifier,
    shop: ShopUiModel,
    openShopDetail: (Int) -> Unit,
    initiateWayFinding: (ShopUiModel) -> Unit,
) {
    ContentCard(
        modifier = modifier
            .animateContentSize()
            .padding(
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = SpacingXXLarge,
            ),
        sponsor = {
            shop.sponsor?.let {
                SponsorCard(
                    modifier = Modifier
                        .background(White)
                        .padding(SpacingNormal),
                    sponsor = it,
                )
            }
        },
        imageUrl = shop.thumbnailUrl,
        imageCaption = {
            if (shop.isFeatured) {
                FeaturedShopPillWidget(
                    modifier = Modifier.tag(FEATURED_PILL),
                )
            }
        },
        contentBody = {
            ShopCardContent(
                shop = shop,
                openShopDetail = openShopDetail,
                initiateWayFinding = initiateWayFinding,
            )
        },
    )
}

@Composable
private fun ShopCardContent(
    modifier: Modifier = Modifier,
    shop: ShopUiModel,
    openShopDetail: (Int) -> Unit,
    initiateWayFinding: (ShopUiModel) -> Unit,
) {
    Column(
        modifier = modifier.padding(SpacingNormal),
    ) {
        SixflagsText.H5(text = shop.name, modifier = Modifier.tag(SHOP_NAME_LABEL))
        VerticalSpacer(size = SpacingXSmall)
        Row(verticalAlignment = CenterVertically) {
            SixflagsButton.Primary(
                text = stringResource(id = R.string.Retail_ViewDetails_Label),
                onClick = { openShopDetail(shop.id) },
                modifier = Modifier
                    .weight(ONE)
                    .tag(VIEW_DETAILS_CTA),
            )
            if (shop.showWayFindingCTA) {
                HorizontalSpacer(SpacingXXXSmall)
                WayFindingPill(
                    modifier = Modifier.tag(GET_DIRECTIONS_CTA),
                    onClick = { initiateWayFinding(shop) },
                )
            }
        }
    }
}

@Composable
private fun FeaturedShopPillWidget(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = CenterVertically,
        modifier = modifier
            .padding(SpacingXLarge)
            .background(
                color = SecondaryDarkBlue,
                shape = RoundedCornerShape(SpacingLarge),
            )
            .padding(
                vertical = SpacingXXXXXSmall,
                horizontal = SpacingXXSmall,
            ),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_featured_star),
            contentDescription = null,
            tint = White,
        )
        HorizontalSpacer(SpacingXXXSmall)
        SixflagsText.Body(
            text = stringResource(id = R.string.Retail_Featured_Label),
            textColor = White,
            textSize = TextSizeSmall,
        )
    }
}

@Suppress("FunctionName", "standard:function-naming")
private fun LazyListScope.LoadingContent() {
    item {
        Box(
            modifier = Modifier
                .fillMaxWidth(PERCENT_85)
                .padding(SpacingLarge)
                .height(LoadingTitleTextHeight)
                .shimmerBackground(RoundedCornerShape(PERCENT_HALF)),
        )
    }
    items(CAROUSEL_LOADING_ITEM_COUNT) {
        LoadingCard(
            modifier = Modifier
                .background(color = White)
                .padding(SpacingLarge),
        )
    }
}

@Suppress("FunctionName")
private fun LazyListScope.ShopListContent(
    titleText: String,
    shops: List<ShopUiModel>,
    navigateToShop: (Int) -> Unit,
    initiateWayFinding: (ShopUiModel) -> Unit,
) {
    item {
        SixflagsText.H4(
            text = titleText,
            modifier = Modifier
                .padding(SpacingLarge)
                .tag(HEADER_TITLE),
        )
    }
    items(shops) { shop ->
        ShopCard(
            shop = shop,
            openShopDetail = navigateToShop,
            initiateWayFinding = initiateWayFinding,
            modifier = Modifier.tag(RETAIL_CARD),
        )
    }
}

@Preview
@Composable
private fun ShopCard_Preview() {
    ShopCard(
        shop = ShopUiModel(
            id = 1,
            name = "Buffalo Trading Post",
            description = "",
            isFeatured = true,
            location = LocationUiModel(0.0, 0.0),
            thumbnailUrl = "",
            showWayFindingCTA = true,
            sponsor = SponsorUiModel(
                caption = "Presented by",
                logoUrl = "https://staging-static.6flags.com/wp-content/uploads/Twix-Logo.png",
            ),
        ),
        openShopDetail = {},
        initiateWayFinding = {},
    )
}

@Preview
@Composable
private fun ToolbarWidget_Preview() {
    ToolbarWidget(navigateBack = {}, openMerchStore = {})
}

private const val SCROLL_OFFSET = 200
