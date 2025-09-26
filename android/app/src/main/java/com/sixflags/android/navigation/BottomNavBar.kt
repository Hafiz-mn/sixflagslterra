package com.sixflags.android.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.LocalNavigationScrollHandler
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.core.ui.theme.BottomNavInactiveIconGrey
import com.sixflags.android.core.ui.theme.BottomNavInactiveTextGrey
import com.sixflags.android.core.ui.theme.Dimens.ElevationBottomNav
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.NavbarTextSize
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXXSmall
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.features.dining.navigation.DiningDestination
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.map.navigation.MapDestination
import com.sixflags.android.navigation.graphs.DiningGraph
import com.sixflags.android.navigation.graphs.MapGraph
import com.sixflags.android.navigation.graphs.ParkHomeGraph
import com.sixflags.android.navigation.graphs.PassesGraph
import com.sixflags.android.navigation.graphs.RideGraph
import com.sixflags.android.passes.navigation.PassesDestination
import com.sixflags.android.ride.navigation.RideDestination
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsEvent
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.DiningViewed
import com.sixflags.kmp.core.ui.analytics.events.MapEvents.MapViewed
import com.sixflags.kmp.core.ui.analytics.events.MapKeys.ORIGIN_MAP_TAB
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.MyPassedViewed
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.ORIGIN_PASSES_TAB
import com.sixflags.kmp.core.ui.analytics.events.RideEvents.RidesViewed
import com.sixflags.kmp.utils.UiTags.BottomNavigation.DINING
import com.sixflags.kmp.utils.UiTags.BottomNavigation.MAP
import com.sixflags.kmp.utils.UiTags.BottomNavigation.PARK
import com.sixflags.kmp.utils.UiTags.BottomNavigation.PASSES
import com.sixflags.kmp.utils.UiTags.BottomNavigation.RIDES

@Composable
fun BottomNavBar(
    isTabSelected: (BottomTab) -> Boolean,
    onTabSelected: (BottomTab) -> Unit,
) {
    val scrollHandler = LocalNavigationScrollHandler.current
    Column(
        modifier = Modifier
            .background(color = White)
            .navigationBarsPadding(),
    ) {
        BottomNavigation(
            elevation = ElevationBottomNav,
            backgroundColor = White,
        ) {
            BOTTOM_TABS.forEach { tab ->
                val isSelected = isTabSelected(tab)
                BottomNavigationItem(
                    modifier = Modifier.tag(tab.tag),
                    selected = isSelected,
                    onClick = {
                        scrollHandler.emit()
                        onTabSelected(tab)
                    },
                    icon = {
                        Icon(
                            modifier = Modifier
                                .size(IconDefault)
                                .padding(bottom = SpacingXXXXXXSmall),
                            painter = painterResource(id = tab.iconRes),
                            contentDescription = null,
                            tint = if (isSelected) SecondaryDarkBlue else BottomNavInactiveIconGrey,
                        )
                    },
                    label = {
                        BottomNavLabelWidget(
                            isSelected = isSelected,
                            labelText = stringResource(id = tab.labelRes),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun BottomNavLabelWidget(
    isSelected: Boolean,
    labelText: String,
) {
    if (isSelected) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(PERCENT_HALF))
                .background(TertiaryLight)
                .padding(horizontal = SpacingXXXXSmall, vertical = SpacingXXXXXXSmall),
        ) {
            SixflagsText.Pill(
                text = labelText,
                textColor = SecondaryDarkBlue,
                textAlign = TextAlign.Center,
                textSize = NavbarTextSize,
                modifier = Modifier.align(Center),
                maxLines = 1,
            )
        }
    } else {
        SixflagsText.Pill(
            text = labelText,
            textColor = BottomNavInactiveTextGrey,
            textSize = NavbarTextSize,
        )
    }
}

data class BottomTab(
    val graph: Graph,
    val startDestinationRoute: String,
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int,
    val tag: String,
    val event: AnalyticsEvent? = null,
)

val BOTTOM_TABS = listOf(
    BottomTab(
        graph = ParkHomeGraph,
        startDestinationRoute = HomeDestination.ParkHome.createRoute(ParkHomeGraph),
        iconRes = R.drawable.ic_home,
        labelRes = R.string.BottomNavigation_Park_Label,
        tag = PARK,
    ),
    BottomTab(
        graph = RideGraph,
        startDestinationRoute = RideDestination.RideList.createRoute(RideGraph),
        iconRes = R.drawable.ic_rides,
        labelRes = R.string.BottomNavigation_Rides_Label,
        tag = RIDES,
        event = RidesViewed,
    ),
    BottomTab(
        graph = PassesGraph,
        startDestinationRoute = PassesDestination.MyPasses.createRoute(PassesGraph),
        iconRes = R.drawable.ic_passes,
        labelRes = R.string.BottomNavigation_Passes_Label,
        tag = PASSES,
        event = MyPassedViewed(origin = ORIGIN_PASSES_TAB),
    ),
    BottomTab(
        graph = MapGraph,
        startDestinationRoute = MapDestination.Map.createRoute(MapGraph),
        iconRes = R.drawable.ic_map,
        labelRes = R.string.BottomNavigation_Map_Label,
        tag = MAP,
        event = MapViewed(origin = ORIGIN_MAP_TAB),
    ),
    BottomTab(
        graph = DiningGraph,
        startDestinationRoute = DiningDestination.RestaurantList.createRoute(DiningGraph),
        iconRes = R.drawable.ic_dining,
        labelRes = R.string.BottomNavigation_Dining_Label,
        tag = DINING,
        event = DiningViewed,
    ),
)
