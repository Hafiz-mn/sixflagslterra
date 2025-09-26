package com.sixflags.android.home.navigation

import android.content.Context
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType.Companion.BoolType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.home.navigation.HomeArgs.SHOULD_REPLACE_STACK
import com.sixflags.android.home.navigation.HomeDestination.AwayFromPark
import com.sixflags.android.home.screens.AwayFromParkScreen
import com.sixflags.android.home.screens.ParkHomeScreen
import com.sixflags.android.home.screens.SelectParkListScreen
import com.sixflags.android.home.screens.SelectParkMapScreen
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.home.presentation.awayfrompark.AwayFromParkViewModel
import com.sixflags.kmp.home.presentation.parkhome.ParkHomeViewModel
import com.sixflags.kmp.home.presentation.selectpark.list.SelectParkListViewModel
import com.sixflags.kmp.home.presentation.selectpark.map.SelectParkMapViewModel

sealed class HomeDestination {
    object AwayFromPark : Destination("away-from-park")

    object ParkHome : Destination("at-park")

    object SelectParkList : Destination("select-park-list/{$SHOULD_REPLACE_STACK}") {
        fun createRoute(graph: Graph, shouldReplaceStack: Boolean): String {
            return "${graph.route}/select-park-list/$shouldReplaceStack"
        }
    }

    object SelectParkMap : Destination("select-park-map/{$SHOULD_REPLACE_STACK}") {
        fun createRoute(graph: Graph, shouldReplaceStack: Boolean): String {
            return "${graph.route}/select-park-map/$shouldReplaceStack"
        }
    }
}

object HomeArgs {
    const val SHOULD_REPLACE_STACK = "shouldReplaceStack"
}

fun NavGraphBuilder.addAwayFromParkScreen(
    graph: Graph,
    navigateToSelectPark: () -> Unit,
    navigateToScanTicket: () -> Unit,
    navigateToMyPasses: () -> Unit,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToBuyPasses: () -> Unit,
) {
    composable(route = AwayFromPark.createRoute(graph)) { navEntry ->
        val viewModel: AwayFromParkViewModel by navEntry.salientViewModel()
        toggleBottomNav(false)
        AwayFromParkScreen(
            viewModel = viewModel,
            navigateToSelectPark = navigateToSelectPark,
            navigateToScanPass = navigateToScanTicket,
            navigateToMyPasses = navigateToMyPasses,
            toggleNavDrawer = toggleNavDrawer,
            navigateToWebView = navigateToWebView,
            navigateToBuyPasses = navigateToBuyPasses,
        )
    }
}

@Suppress("LongParameterList")
fun NavGraphBuilder.addParkHomeScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToScanPass: () -> Unit,
    navigateToPasses: () -> Unit,
    navigateToRides: () -> Unit,
    navigateToDining: () -> Unit,
    navigateToMap: () -> Unit,
    navigateToShops: () -> Unit,
    navigateToEvents: () -> Unit,
    navigateToShows: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToRestaurant: (Int) -> Unit,
    navigateToShopDetail: (Int) -> Unit,
    navigateToShowDetail: (Int) -> Unit,
    navigateToRideDetail: (Int) -> Unit,
    navigateToGamingHouse: () -> Unit,
    analyticsHandler: AnalyticsHandler,
    navigateToBuyPasses: () -> Unit,
    navigateToRestaurantList: () -> Unit,
) {
    composable(
        route = HomeDestination.ParkHome.createRoute(graph),
    ) { navEntry ->
        val viewModel: ParkHomeViewModel by navEntry.salientViewModel()
        toggleBottomNav(true)
        ParkHomeScreen(
            viewModel = viewModel,
            navigateToScanPass = navigateToScanPass,
            navigateToPasses = navigateToPasses,
            toggleNavDrawer = toggleNavDrawer,
            navigateToMap = navigateToMap,
            navigateToRides = navigateToRides,
            navigateToDining = navigateToDining,
            navigateToShops = navigateToShops,
            navigateToEvents = navigateToEvents,
            navigateToShows = navigateToShows,
            navigateToWebView = navigateToWebView,
            navigateToRestaurant = { restaurantId -> navigateToRestaurant(restaurantId) },
            navigateToShopDetail = { shopId -> navigateToShopDetail(shopId) },
            navigateToShowDetail = { showId -> navigateToShowDetail(showId) },
            navigateToRideDetail = { rideId -> navigateToRideDetail(rideId) },
            navigateToGamingHouse = navigateToGamingHouse,
            analyticsHandler = analyticsHandler,
            navigateToBuyPasses = navigateToBuyPasses,
            navigateToRestaurantList = navigateToRestaurantList,
        )
    }
}

fun NavGraphBuilder.addSelectParkListScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    onParkSelected: (parkId: Int) -> Unit,
    navigateBack: () -> Unit,
    navigateToMap: (shouldReplaceStack: Boolean) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    composable(
        route = HomeDestination.SelectParkList.createRoute(graph),
        arguments =
        listOf(
            navArgument(SHOULD_REPLACE_STACK) {
                type = BoolType
                defaultValue = false
            },
        ),
    ) {
        val viewModel: SelectParkListViewModel by it.salientViewModel()
        val shouldReplaceStack: Boolean = it.argument(SHOULD_REPLACE_STACK)
        toggleBottomNav(false)
        SelectParkListScreen(
            viewModel = viewModel,
            shouldReplaceStack = shouldReplaceStack,
            onParkSelected = onParkSelected,
            navigateBack = navigateBack,
            navigateToMap = { navigateToMap(shouldReplaceStack) },
            navigateToWebView = navigateToWebView,
        )
    }
}

fun NavGraphBuilder.addSelectParkMapScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    onParkSelected: (parkId: Int) -> Unit,
) {
    composable(
        route = HomeDestination.SelectParkMap.createRoute(graph),
        arguments =
        listOf(
            navArgument(SHOULD_REPLACE_STACK) {
                type = BoolType
                defaultValue = false
            },
        ),
    ) {
        val viewModel: SelectParkMapViewModel by it.salientViewModel()
        toggleBottomNav(false)
        SelectParkMapScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            shouldReplaceStack = it.argument(SHOULD_REPLACE_STACK),
            onParkSelected = onParkSelected,
        )
    }
}

/**
 * Extracting as a separate component as each of these screens in this flow are used and added in
 * multiple graphs:
 * AwayFromPark || ParkHome || Passes.
 */
fun NavGraphBuilder.addSelectParkScreens(
    graph: Graph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToBuyPass: (parkId: Int) -> Unit = {},
    navigateToWebView: (Context, String) -> Unit,
) {
    addSelectParkListScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        onParkSelected = navigateToBuyPass,
        navigateBack = navController::navigateUp,
        navigateToMap = { shouldReplaceStack ->
            navController.navigate(
                HomeDestination.SelectParkMap.createRoute(graph, shouldReplaceStack),
            )
        },
        navigateToWebView = navigateToWebView,
    )
    addSelectParkMapScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        onParkSelected = navigateToBuyPass,
        navigateBack = navController::navigateUp,
    )
}
