package com.sixflags.android.features.dining.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.ContentCard
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingPill
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.dining.R
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantUiModel
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_CARD
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_CUISINE
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_DESCRIPTION
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_TITLE
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_VIEW_MENU_CTA

@Suppress("LongMethod")
@Composable
fun RestaurantCard(
    modifier: Modifier = Modifier,
    restaurant: RestaurantUiModel,
    onViewMenuClick: () -> Unit,
    onDirectionsClick: () -> Unit,
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    ContentCard(
        modifier = modifier
            .animateContentSize()
            .padding(
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = SpacingXXLarge,
            )
            .tag(RESTAURANT_CARD),
        sponsor = {
            if (restaurant.sponsor != null) {
                SponsorCard(
                    modifier = Modifier
                        .background(White)
                        .padding(SpacingNormal),
                    sponsor = restaurant.sponsor!!,
                )
            }
        },
        imageUrl = restaurant.imageUrl,
        contentBody = {
            Column(
                modifier = Modifier.padding(SpacingNormal),
            ) {
                SixflagsText.Body(
                    modifier = modifier.tag(RESTAURANT_CUISINE),
                    text = restaurant.cuisineLabelText,
                    textSize = TextSizeSmall,
                    textColor = Color.Black,
                )
                VerticalSpacer(size = SpacingXXXSmall)
                SixflagsText.H5(
                    modifier = modifier.tag(RESTAURANT_TITLE),
                    text = restaurant.name,
                )
                VerticalSpacer(size = SpacingXXXSmall)
                SixflagsText.Body(
                    modifier = Modifier
                        .animateContentSize()
                        .clickable { isExpanded = !isExpanded }
                        .tag(RESTAURANT_DESCRIPTION),
                    text = restaurant.description,
                    textSize = TextSizeSmall,
                    textColor = Tertiary,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                )
                RestaurantExtras(
                    showDiningPass = restaurant.acceptsDiningPass,
                    showFoodOrdering = restaurant.hasMobileFoodOrdering,
                )
                VerticalSpacer(size = SpacingNormal)
                RestaurantActions(
                    onViewMenuClick = onViewMenuClick,
                    showGetDirections = restaurant.showWayFindingCTA,
                    onDirectionsClick = onDirectionsClick,
                )
            }
        },
    )
}

@Composable
fun RestaurantActions(
    onViewMenuClick: () -> Unit,
    showGetDirections: Boolean,
    onDirectionsClick: () -> Unit,
) {
    Row(
        verticalAlignment = CenterVertically,
    ) {
        SixflagsButton.Primary(
            modifier = Modifier
                .weight(ONE)
                .tag(RESTAURANT_VIEW_MENU_CTA),
            text = stringResource(id = R.string.Restaurants_ViewMenu_Label),
            onClick = onViewMenuClick,
        )
        if (showGetDirections) {
            HorizontalSpacer(SpacingXXXSmall)
            WayFindingPill(
                modifier = Modifier.tag(GET_DIRECTIONS_CTA),
                onClick = onDirectionsClick,
            )
        }
    }
}
