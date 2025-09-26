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
import com.sixflags.android.core.ui.components.ShopCard
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.theme.Dimens.RideCardMaxWidth
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent
import com.sixflags.kmp.home.presentation.parkhome.model.ShopUiModel

@Composable
fun ShopsCarousel(
    modifier: Modifier = Modifier,
    model: ParkHomeContent.ShopsComponent,
    onViewShop: (shopId: Int) -> Unit,
    onGetDirections: (locationName: String, locationLat: Double, locationLong: Double, id: Int) -> Unit,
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
                    itemsIndexed(model.shops) { index, shop ->
                        ShopCard(
                            shop = shop,
                            onViewShop = { onViewShop(shop.id) },
                            onGetDirections = {
                                onGetDirections(
                                    shop.name,
                                    shop.location.latitude,
                                    shop.location.longitude,
                                    shop.id,
                                )
                            },
                        )
                        if (index < model.shops.size - 1) {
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
private fun ShopsCarousel_Preview() {
    val shop = ShopUiModel(
        id = 1,
        name = "Buffalo Trading Post",
        thumbnailUrl = "",
        showDirectionsCta = true,
        location = LocationUiModel(
            latitude = 0.0,
            longitude = 0.0,
        ),
        sponsor = null,
    )
    val content = ParkHomeContent.ShopsComponent(
        isStartBlock = false,
        isEndBlock = false,
        inProgress = false,
        errorMessage = null,
        title = "Shops",
        caption = "Bringing home the perfect souvenir",
        showSeeAllCta = true,
        shops = listOf(shop),
    )

    ShopsCarousel(
        model = content,
        onViewShop = {},
        onGetDirections = { _, _, _, _ -> },
        reloadContent = {},
        onSeeAllClick = {},
    )
}
