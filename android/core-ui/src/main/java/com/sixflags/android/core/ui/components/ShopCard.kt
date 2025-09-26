package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceEvenly
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.TWO
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.RideCardImageHeight
import com.sixflags.android.core.ui.theme.Dimens.RideCardMaxWidth
import com.sixflags.android.core.ui.theme.Dimens.ShopCardHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShopUiModel
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Home.SHOP_TITLE
import com.sixflags.kmp.utils.UiTags.Home.VIEW_SHOP_CTA
import com.sixflags.kmp.utils.UiTags.ShopList.RETAIL_CARD

@Composable
fun ShopCard(
    shop: ShopUiModel,
    onViewShop: (shopId: Int) -> Unit,
    onGetDirections: (shop: ShopUiModel) -> Unit = {},
) {
    ContentCard(
        modifier = Modifier
            .width(RideCardMaxWidth)
            .height(ShopCardHeight)
            .tag(RETAIL_CARD),
        imageUrl = shop.thumbnailUrl,
        imageHeight = RideCardImageHeight,
        imageBottomCaption = {
            if (shop.sponsor != null) {
                SponsorCard(
                    modifier = Modifier
                        .padding(SpacingNormal)
                        .background(White),
                    sponsor = shop.sponsor!!,
                    shouldShowDivider = true,
                )
            }
        },
        contentBody = {
            Column(
                modifier = Modifier
                    .padding(SpacingLarge),
            ) {
                SixflagsText.H5(
                    modifier = Modifier.tag(SHOP_TITLE),
                    text = shop.name,
                    maxLines = 2,
                )
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = BottomCenter,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = SpaceEvenly,
                        verticalAlignment = CenterVertically,
                    ) {
                        SixflagsButton.Primary(
                            text = stringResource(id = R.string.Common_ViewShop_Label),
                            onClick = { onViewShop(shop.id) },
                            modifier = Modifier
                                .weight(TWO)
                                .tag(VIEW_SHOP_CTA),
                        )
                        if (shop.showDirectionsCta) {
                            HorizontalSpacer(SpacingXXXSmall)
                            WayFindingPill(
                                onClick = { onGetDirections(shop) },
                                modifier = Modifier.tag(GET_DIRECTIONS_CTA),
                            )
                        }
                    }
                }
            }
        },
    )
}

@Preview
@Composable
private fun ShopCard_Preview() {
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
    ShopCard(shop = shop, onViewShop = {})
}
