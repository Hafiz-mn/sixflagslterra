package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.core.UiConstants.NO_PARK
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.event.navigation.EventDestination
import com.sixflags.android.event.navigation.addEventListScreen
import com.sixflags.android.features.dining.navigation.DiningDestination
import com.sixflags.android.gaming.navigation.GamingDestination
import com.sixflags.android.gaming.navigation.addGamingHouseScreens
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.home.navigation.addParkHomeScreen
import com.sixflags.android.home.navigation.addSelectParkScreens
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.navigateBottomTab
import com.sixflags.android.passes.navigation.PassesDestination
import com.sixflags.android.retail.navigation.RetailDestination
import com.sixflags.android.retail.navigation.addShopDetailScreen
import com.sixflags.android.retail.navigation.addShopListScreen
import com.sixflags.android.ride.navigation.RideDestination
import com.sixflags.android.ride.navigation.addRideDetailScreen
import com.sixflags.android.show.navigation.ShowDestination
import com.sixflags.android.show.navigation.addShowDetailScreen
import com.sixflags.android.show.navigation.addShowListScreen
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler

object ParkHomeGraph : Graph("park-home")

@Suppress("LongMethod")
fun NavGraphBuilder.addParkHomeGraph(
    graph: Graph = ParkHomeGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    analyticsHandler: AnalyticsHandler,
) {
    navigation(
        route = graph.route,
        startDestination = HomeDestination.ParkHome.createRoute(graph),
    ) {
        addParkHomeScreen(
            graph = graph,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
            navigateToScanPass = {
                navController.navigate(PassesDestination.ScanPass.createRoute(graph))
            },
            navigateToPasses = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is PassesGraph })
            },
            navigateToMap = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
            },
            navigateToRides = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is RideGraph })
            },
            navigateToDining = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is DiningGraph })
            },
            navigateToShops = {
                navController.navigate(RetailDestination.ShopList.createRoute(graph))
            },
            navigateToEvents = {
                navController.navigate(EventDestination.EventList.createRoute(graph))
            },
            navigateToShows = {
                navController.navigate(ShowDestination.ShowList.createRoute(graph))
            },
            navigateToWebView = { context, url ->
                context.launchUrl(url)
            },
            navigateToRestaurant = { restaurantId ->
                navController.navigate(
                    DiningDestination.RestaurantMenu.createRoute(graph, restaurantId),
                )
            },
            navigateToShopDetail = { shopId ->
                navController.navigate(RetailDestination.ShopDetail.createRoute(graph, shopId))
            },
            navigateToShowDetail = { showId ->
                navController.navigate(ShowDestination.ShowDetail.createRoute(graph, showId))
            },
            navigateToRideDetail = { rideId ->
                navController.navigate(RideDestination.RideDetail.createRoute(graph, rideId))
            },
            navigateToGamingHouse = {
                navController.navigate(GamingDestination.Signup.createRoute(graph))
            },
            analyticsHandler = analyticsHandler,
            navigateToBuyPasses = {
                // We don't need to provide a parkId as the domain model will have a `selectedPark`
                // therefore the park is retrieved from the view model.
                navController.navigate(
                    PassesDestination.BuyPass.createRoute(
                        graph = graph,
                        parkId = NO_PARK,
                    ),
                )
            },
            navigateToRestaurantList = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is DiningGraph })
            },
        )
        addSelectParkScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            navigateToWebView = { context, url -> context.launchUrl(url) },
        )
        addMyPassesScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addPassLookupScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
        )
        addShopListScreen(
            graph = graph,
            navigateBack = navController::navigateUp,
            hasBottomNav = true,
            toggleBottomNav = toggleBottomNav,
            navigateToShop = { shopId ->
                navController.navigate(RetailDestination.ShopDetail.createRoute(graph, shopId))
            },
            navigateToMap = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
            },
            navigateToWebView = { context, url -> context.launchUrl(url) },
        )
        addShopDetailScreen(
            graph = graph,
            navigateBack = navController::navigateUp,
            hasBottomNav = false,
            toggleBottomNav = toggleBottomNav,
            navigateToMap = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
            },
        )
        addEventListScreen(
            graph = graph,
            navController = navController,
            hasBottomNav = true,
            toggleBottomNav = toggleBottomNav,
            navigateToWebView = { context, url -> context.launchUrl(url) },
            navigateToGamingHouse = {
                navController.navigate(GamingDestination.Signup.createRoute(graph))
            },
        )
        addShowListScreen(
            graph = graph,
            navController = navController,
            hasBottomNav = true,
            toggleBottomNav = toggleBottomNav,
        )
        addShowDetailScreen(
            graph = graph,
            navController = navController,
            hasBottomNav = false,
            toggleBottomNav = toggleBottomNav,
            navigateToMap = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
            },
        )
        addDiningScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addRideDetailScreen(
            graph = graph,
            isParkHome = false,
            toggleBottomNav = toggleBottomNav,
            navigateToMap = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
            },
            navigateBack = navController::navigateUp,
            navigateToWebView = { context, url -> context.launchUrl(url) },
        )
        addGamingHouseScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            navigateToPasses = {
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is PassesGraph })
            },
        )
    }
}
