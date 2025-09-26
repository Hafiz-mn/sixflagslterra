package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.navigateBottomTab
import com.sixflags.android.ride.navigation.RideDestination
import com.sixflags.android.ride.navigation.addRideDetailScreen
import com.sixflags.android.ride.navigation.addRideListScreen

object RideGraph : Graph("ride")

fun NavGraphBuilder.addRideGraph(
    graph: Graph = RideGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    navigation(
        route = graph.route,
        startDestination = RideDestination.RideList.createRoute(graph),
    ) {
        addRideScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
    }
}

fun NavGraphBuilder.addRideScreens(
    graph: Graph = RideGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    addRideListScreen(
        graph = graph,
        isParkHome = true,
        toggleBottomNav = toggleBottomNav,
        toggleNavDrawer = toggleNavDrawer,
        navigateToRideDetails = { rideId ->
            navController.navigate(
                RideDestination.RideDetail.createRoute(graph, rideId),
            )
        },
        navigateToWebView = { context, url -> context.launchUrl(url) },
    )

    addRideDetailScreen(
        graph = graph,
        isParkHome = true,
        toggleBottomNav = toggleBottomNav,
        navigateToMap = {
            navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
        },
        navigateBack = navController::navigateUp,
        navigateToWebView = { context, url -> context.launchUrl(url) },
    )
}
