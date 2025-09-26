package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.map.navigation.MapDestination
import com.sixflags.android.map.navigation.addFiltersScreen
import com.sixflags.android.map.navigation.addMapScreen
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.navigateBottomTab
import com.sixflags.android.retail.navigation.RetailDestination
import com.sixflags.android.retail.navigation.addRetailScreens

object MapGraph : Graph("map")

@Suppress("LongMethod")
fun NavGraphBuilder.addMapGraph(
    graph: Graph = MapGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    navigation(
        route = graph.route,
        startDestination = MapDestination.Map.createRoute(graph),
    ) {
        addMapScreen(
            graph = graph,
            hasBottomNav = true,
            toggleBottomNav = toggleBottomNav,
        )
        addFiltersScreen(
            graph = graph,
            hasBottomNav = false,
            toggleBottomNav = toggleBottomNav,
            navigateBack = navController::navigateUp,
        )
        addRideScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addDiningScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addRetailScreens(
            graph = graph,
            navController = navController,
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
    }
}
