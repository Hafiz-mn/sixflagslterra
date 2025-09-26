package com.sixflags.android.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.Start
import androidx.compose.foundation.layout.Arrangement.Top
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.IconSmall
import com.sixflags.android.core.ui.theme.Dimens.IconXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.home.R
import com.sixflags.kmp.home.presentation.parkhome.model.RestaurantUiModel
import com.sixflags.kmp.utils.UiTags.Home.FEATURED_RESTAURANT_ITEM
import com.sixflags.kmp.utils.UiTags.Home.FEATURED_RESTAURANT_NAME
import com.sixflags.kmp.utils.UiTags.Home.FEATURED_RESTAURANT_TYPE

@Suppress("LongMethod")
@Composable
fun FeaturedRestaurantWidget(
    modifier: Modifier = Modifier,
    restaurant: RestaurantUiModel,
    onRestaurantClick: () -> Unit,
) {
    var mobileOrderingMaxTextSize by remember { mutableStateOf(TextSizeDefault) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onRestaurantClick)
            .padding(top = SpacingNormal)
            .tag(FEATURED_RESTAURANT_ITEM),
    ) {
        Row(
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically,
        ) {
            RemoteImage(
                imageUrl = restaurant.imageUrl,
                modifier = Modifier
                    .size(IconXXXLarge)
                    .clip(RoundedCornerShape(RadiusLarge)),
            )

            HorizontalSpacer(SpacingXSmall)

            Column(
                verticalArrangement = Top,
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                if (restaurant.sponsor != null) {
                    SponsorCard(
                        modifier = Modifier.padding(bottom = SpacingXXXXXXSmall),
                        arrangement = Start,
                        sponsor = restaurant.sponsor!!,
                        shouldShowDivider = false,
                    )
                }
                SixflagsText.BodySemiBold(
                    modifier = Modifier.tag(FEATURED_RESTAURANT_TYPE),
                    text = restaurant.cuisineTypeText,
                    maxLines = 1,
                    textSize = TextSizeSmall,
                )
                VerticalSpacer(SpacingXXXXXSmall)
                SixflagsText.H5(
                    modifier = Modifier.tag(FEATURED_RESTAURANT_NAME),
                    text = restaurant.name,
                    maxLines = 2,
                )
                if (restaurant.hasMobileFoodOrdering) {
                    VerticalSpacer(SpacingXXXXXSmall)
                    Row(
                        verticalAlignment = CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_mobile_ordering),
                            contentDescription = null,
                            modifier = Modifier.size(IconSmall),
                        )
                        HorizontalSpacer(SpacingXXXXXSmall)
                        SixflagsText.BodySemiBold(
                            text = stringResource(id = R.string.Home_RestaurantsMobileOrdering_Label),
                            maxLines = 1,
                            textColor = TertiaryDarkGreen,
                            textSize = mobileOrderingMaxTextSize,
                            onTextLayout = { textLayoutResult ->
                                // Autosizability implemented using
                                // https://medium.com/tech-takeaways/responsive-auto-resizing-text-with-jetpack-compose-b8238aaf0e09

                                val maxCurrentLineIndex = textLayoutResult.lineCount - 1

                                if (textLayoutResult.isLineEllipsized(maxCurrentLineIndex)) {
                                    mobileOrderingMaxTextSize =
                                        mobileOrderingMaxTextSize.times(PERCENT_80)
                                }
                            },
                        )
                    }
                }
            }
        }
        VerticalSpacer(SpacingNormal)
        ColumnDivider()
    }
}

@Preview(showBackground = true)
@Composable
private fun FeaturedRestaurantWidget_Preview() {
    val restaurant = RestaurantUiModel(
        restaurantId = 1,
        name = "Fill the Thrill on Main Street",
        imageUrl = "",
        cuisineTypeText = "American",
        hasMobileFoodOrdering = true,
        sponsor = null,
    )

    FeaturedRestaurantWidget(restaurant = restaurant, onRestaurantClick = {})
}
