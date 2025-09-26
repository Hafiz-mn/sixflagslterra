package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.features.dining.navigation.DiningDestination
import com.sixflags.android.features.dining.navigation.addBagScreen
import com.sixflags.android.features.dining.navigation.addConfirmFoodOrderScreen
import com.sixflags.android.features.dining.navigation.addDiningPassScreen
import com.sixflags.android.features.dining.navigation.addFoodOrderDetailScreen
import com.sixflags.android.features.dining.navigation.addFoodOrderListScreen
import com.sixflags.android.features.dining.navigation.addFoodOrderResultScreen
import com.sixflags.android.features.dining.navigation.addMenuItemScreen
import com.sixflags.android.features.dining.navigation.addRestaurantListScreen
import com.sixflags.android.features.dining.navigation.addRestaurantMenuScreen
import com.sixflags.android.features.dining.navigation.addRestaurantMenuWebView
import com.sixflags.android.features.dining.navigation.selectDiningPassScreen
import com.sixflags.android.navigation.BOTTOM_TABS
import com.sixflags.android.navigation.navigateBottomTab

object DiningGraph : Graph("dining")

fun NavGraphBuilder.addDiningGraph(
    graph: Graph = DiningGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    navigation(
        route = graph.route,
        startDestination = DiningDestination.RestaurantList.createRoute(graph),
    ) {
        addDiningScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
    }
}

@Suppress("LongMethod")
fun NavGraphBuilder.addDiningScreens(
    graph: Graph = DiningGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    addRestaurantListScreen(
        graph = graph,
        hasBottomNav = true,
        toggleBottomNav = toggleBottomNav,
        navigateToRestaurant = { context, restId, hasMobileFoodOrdering, isInsidePark ->
            if (hasMobileFoodOrdering) {
                navController.navigate(
                    DiningDestination.RestaurantMenuWebView.createRoute(
                        graph = graph,
                        restaurantUrl = "$restId",
                        isInsidePark = isInsidePark,
                    ),
                )
            } else {
                navController.navigate(DiningDestination.RestaurantMenu.createRoute(graph, restId))
            }
        },
        navigateToMap = {
            navController.navigateBottomTab(BOTTOM_TABS.first { it.graph is MapGraph })
        },
        toggleNavDrawer = toggleNavDrawer,
        navigateToOrders = {
            navController.navigate(DiningDestination.FoodOrderList.createRoute(graph))
        },
        navigateToOrderDetail = { orderId ->
            navController.navigate(
                DiningDestination.FoodOrderDetail.createRoute(graph, orderId),
            )
        },
        openWebView = { context, url -> context.launchUrl(url) },
    )
    addRestaurantMenuScreen(
        graph = graph,
        isParkHome = graph is DiningGraph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToMenuItem = { itemId ->
            navController.navigate(
                DiningDestination.MenuItem.createRoute(graph, itemId),
            )
        },
        navigateToBag = { restaurantId ->
            navController.navigate(DiningDestination.Bag.createRoute(graph, restaurantId))
        },
    )
    addRestaurantMenuWebView(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
    )
    addMenuItemScreen(
        graph = graph,
        hasBottomNav = false,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
    )
    addBagScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateToConfirmOrder = { restaurantId: Int ->
            navController.navigate(
                DiningDestination.ConfirmFoodOrder.createRoute(graph, restaurantId),
            )
        },
        navigateBack = navController::navigateUp,
        editBagItem = { itemId, bagLineId ->
            navController.navigate(
                DiningDestination.MenuItem.createRoute(graph, itemId, bagLineId),
            )
        },
        navigateToDiningPass = {
            navController.navigate(DiningDestination.SelectDiningPass.createRoute(graph))
        },
    )
    addConfirmFoodOrderScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToOrderResult = { restaurantId, orderId ->
            navController.navigate(
                DiningDestination.FoodOrderResult.createRoute(graph, restaurantId, orderId),
            ) {
                popUpTo(route = DiningDestination.RestaurantMenu.createRoute(graph)) {
                    inclusive = true
                }
            }
        },
    )
    addFoodOrderResultScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToMap = {
            // Navigates up to restaurant list (which is a tab on park home screen)
            navController.navigateUp()
            // Then navigate to the map tab
            navController.navigateBottomTab(BOTTOM_TABS.first { it.graph == MapGraph })
        },
        navigateToOrderDetail = { orderId ->
            // Navigates up to restaurant list (which is a tab on park home screen)
            navController.navigateUp()
            // Then navigate to order detail screen
            navController.navigate(
                route = DiningDestination.FoodOrderDetail.createRoute(graph, orderId),
            )
        },
    )
    addFoodOrderListScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToFoodOrderDetail = { orderId ->
            navController.navigate(
                DiningDestination.FoodOrderDetail.createRoute(graph, orderId),
            )
        },
    )
    addFoodOrderDetailScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToMap = {
            // Navigates up to restaurant list (which is a tab on park home screen)
            navController.navigateUp()
            // Then navigate to the map tab
            navController.navigateBottomTab(BOTTOM_TABS.first { it.graph == MapGraph })
        },
    )
    addDiningPassScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        onDoneClick = {
            navController.popBackStack(
                route = DiningDestination.SelectDiningPass.createRoute(graph),
                inclusive = true,
            )
        },
    )
    selectDiningPassScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        doneApplyingPass = {
            navController.navigate(
                DiningDestination.DiningPass.createRoute(graph),
            )
        },
    )
    addPassLookupScreens(
        graph = graph,
        navController = navController,
        toggleBottomNav = toggleBottomNav,
    )
}
