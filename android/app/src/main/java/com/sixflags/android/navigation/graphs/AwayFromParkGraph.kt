package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.event.navigation.EventDestination
import com.sixflags.android.features.dining.navigation.DiningDestination
import com.sixflags.android.gaming.navigation.GamingDestination
import com.sixflags.android.gaming.navigation.addGamingHouseScreens
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.home.navigation.addAwayFromParkScreen
import com.sixflags.android.home.navigation.addParkHomeScreen
import com.sixflags.android.home.navigation.addSelectParkScreens
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.navigateBottomTab
import com.sixflags.android.passes.navigation.PassesDestination
import com.sixflags.android.retail.navigation.RetailDestination
import com.sixflags.android.ride.navigation.RideDestination
import com.sixflags.android.show.navigation.ShowDestination
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN_HOME
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.BuyPassesIntent

object AwayFromParkGraph : Graph("away-from-park")

@Suppress("LongMethod")
fun NavGraphBuilder.addAwayFromParkGraph(
    graph: Graph = AwayFromParkGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    analyticsHandler: AnalyticsHandler,
) {
    navigation(
        route = graph.route,
        startDestination = HomeDestination.AwayFromPark.createRoute(graph),
    ) {
        addAwayFromParkScreen(
            graph = graph,
            toggleBottomNav = toggleBottomNav,
            navigateToSelectPark = {
                navController.navigate(
                    HomeDestination.SelectParkList.createRoute(
                        graph = graph,
                        shouldReplaceStack = true,
                    ),
                )
            },
            navigateToScanTicket = {
                navController.navigate(PassesDestination.ScanPass.createRoute(graph))
            },
            navigateToMyPasses = {
                analyticsHandler.logEvent(BuyPassesIntent(origin = ORIGIN_HOME))
                navController.navigate(
                    PassesDestination.MyPasses.createRoute(
                        graph = graph,
                        isAtPark = false,
                    ),
                )
            },
            toggleNavDrawer = toggleNavDrawer,
            navigateToWebView = { context, url ->
                context.launchUrl(url)
            },
            navigateToBuyPasses = {
                navController.navigate(
                    HomeDestination.SelectParkList.createRoute(
                        graph = graph,
                        shouldReplaceStack = false,
                    ),
                )
            },
        )
        addSelectParkScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            navigateToBuyPass = { parkId ->
                // Currently there is only one navigation destination when a park has been
                navController.navigate(PassesDestination.BuyPass.createRoute(graph, parkId))
            },
            navigateToWebView = { context, url ->
                context.launchUrl(url)
            },
        )
        addPassLookupScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
        )
        addMyPassesScreens(
            graph = graph,
            navController = navController,
            toggleNavDrawer = toggleNavDrawer,
        )
        addGamingHouseScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            navigateToPasses = {
                // TODO: Scroll to pass
                navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is PassesGraph })
            },
        )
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
                navController.navigate(
                    HomeDestination.SelectParkList.createRoute(
                        graph = graph,
                        shouldReplaceStack = false,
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
            navigateToBuyPass = { parkId ->
                // Currently there is only one navigation destination when a park has been
                navController.navigate(PassesDestination.BuyPass.createRoute(graph, parkId))
            },
            navigateToWebView = { context, url ->
                context.launchUrl(url)
            },
        )
    }
}
