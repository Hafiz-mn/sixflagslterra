package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.sixflags.android.core.ui.core.UiConstants.NO_PARK
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.home.navigation.addSelectParkScreens
import com.sixflags.android.passes.navigation.PassesDestination
import com.sixflags.android.passes.navigation.addBuyPassDetailScreen
import com.sixflags.android.passes.navigation.addBuyPassScreen
import com.sixflags.android.passes.navigation.addCouponDetailScreen
import com.sixflags.android.passes.navigation.addCouponsScreen
import com.sixflags.android.passes.navigation.addGamingPassDetailScreen
import com.sixflags.android.passes.navigation.addLookUpPassScreen
import com.sixflags.android.passes.navigation.addLookUpSuccessScreen
import com.sixflags.android.passes.navigation.addMyPassesScreen
import com.sixflags.android.passes.navigation.addOrderDetailsScreen
import com.sixflags.android.passes.navigation.addOrdersScreen
import com.sixflags.android.passes.navigation.addPassBenefitsScreen
import com.sixflags.android.passes.navigation.addPassEditLicensePlateScreen
import com.sixflags.android.passes.navigation.addScanPassScreen

object PassesGraph : Graph("passes")

fun NavGraphBuilder.addPassesGraph(
    graph: Graph = PassesGraph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
) {
    navigation(
        route = graph.route,
        startDestination = PassesDestination.MyPasses.createRoute(graph),
    ) {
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
        addSelectParkScreens(
            graph = graph,
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            navigateToWebView = { context, url ->
                context.launchUrl(url)
            },
            navigateToBuyPass = { parkId ->
                navController.navigate(PassesDestination.BuyPass.createRoute(graph, parkId))
            },
        )
    }
}

@Suppress("LongMethod")
fun NavGraphBuilder.addMyPassesScreens(
    graph: Graph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit = {},
    toggleNavDrawer: () -> Unit,
) {
    fun popAddPassStack() {
        navController.popBackStack(
            route = PassesDestination.MyPasses.createRoute(graph),
            inclusive = true,
        )
    }
    addMyPassesScreen(
        graph = graph,
        toggleBottomNav = { toggleBottomNav(graph is PassesGraph) },
        navigateToScanPass = {
            navController.navigate(PassesDestination.ScanPass.createRoute(graph))
        },
        navigateToPassDetail = { folioId ->
            navController.navigate(PassesDestination.PassBenefits.createRoute(graph, folioId))
        },
        navigateToSelectPark = {
            // Invoked when we are in the AwayFromPark graph, therefore we need to push the user
            // to select a park before proceeding.
            navController.navigate(
                HomeDestination.SelectParkList.createRoute(
                    graph = graph,
                    shouldReplaceStack = false,
                ),
            )
        },
        navigateToBuyPasses = {
            // We don't need to provide a parkId as the domain model will have a `selectedPark`
            // therefore the park is retrieved from the view model.
            navController.navigate(PassesDestination.BuyPass.createRoute(graph, NO_PARK))
        },
        toggleNavDrawer = toggleNavDrawer,
        navigateToWebView = { context, url ->
            context.launchUrl(url)
        },
        isParkHome = graph is PassesGraph,
        navigateToGamingPass = { passId ->
            navController.navigate(PassesDestination.GamingPassDetail.createRoute(graph, passId))
        },
        navigateToEditLicensePlate = { folioId, inputId ->
            navController.navigate(PassesDestination.SpeedyPassLicensePlate.createRoute(graph, folioId, inputId))
        },
    )
    addPassEditLicensePlateScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = {
            navController.navigate(PassesDestination.MyPasses.createRoute(graph, isAtPark = true))
        },
        navController = navController,
    )
    addPassBenefitsScreen(
        graph = graph,
        isParkHome = graph is PassesGraph,
        toggleBottomNav = { toggleBottomNav(graph is PassesGraph) },
        navigateBack = navController::navigateUp,
        navigateToCouponList = { folioId, couponType, mediaNumber, parkId ->
            navController.navigate(
                PassesDestination.Coupons.createRoute(
                    graph = graph,
                    folioId = folioId,
                    couponType = couponType,
                    mediaNumber = mediaNumber,
                    parkId = parkId,
                ),
            )
        },
        navigateToWebView = { context, url ->
            context.launchUrl(url)
        },
        navigateToHomeScreen = {
            navController.navigate(
                HomeDestination.ParkHome.createRoute(ParkHomeGraph),
            )
        },
    )
    addCouponsScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateToCouponDetails = { couponCode, type, mediaNumber, excludeBarcode, isRedeemedCoupon ->
            navController.navigate(
                PassesDestination.CouponDetail.createRoute(
                    graph = graph,
                    couponCode = couponCode,
                    couponType = type,
                    mediaNumber = mediaNumber,
                    excludeBarcode = excludeBarcode,
                    redeemedCoupon = isRedeemedCoupon,
                ),
            )
        },
        navigateBack = navController::navigateUp,
    )
    addCouponDetailScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
    )
    addBuyPassScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToPassDetail = { parkId, productId ->
            navController.navigate(
                PassesDestination.BuyPassDetail.createRoute(graph, parkId, productId),
            )
        },
        navigateToWebView = { context, url -> context.launchUrl(url) },
    )
    addBuyPassDetailScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToWebView = { context, url -> context.launchUrl(url) },
    )
    addGamingPassDetailScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
    )
}

/**
 * Extracting as a separate component as each of these screens in this flow are used and added in
 * multiple graphs:
 * AwayFromPark || ParkHome || Passes.
 */
@Suppress("LongMethod")
fun NavGraphBuilder.addPassLookupScreens(
    graph: Graph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
) {
    fun popAddPassStack() {
        navController.popBackStack(
            route = PassesDestination.ScanPass.createRoute(graph),
            inclusive = true,
        )
    }
    addScanPassScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToLookupPass = {
            navController.navigate(PassesDestination.LookUpPass.createRoute(graph))
        },
        navigateToSelectPark = {
            navController.navigate(
                HomeDestination.SelectParkList.createRoute(
                    graph = graph,
                    shouldReplaceStack = false,
                ),
            )
        },
    )
    addLookUpPassScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToOrders = { email, phone ->
            navController.navigate(
                PassesDestination.Orders.createRoute(graph, email, phone),
            )
        },
        popAddPassBackstack = ::popAddPassStack,
    )
    addOrdersScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateToOrderDetail = { orderNumber ->
            navController.navigate(PassesDestination.OrderDetails.createRoute(graph, orderNumber))
        },
        navigateToBuyPass = {
            // If we are on the PassesGraph, then we have a selectedPark in domain, otherwise
            // we need to push the user through the select park flow
            if (graph is PassesGraph) {
                navController.navigate(
                    PassesDestination.BuyPass.createRoute(graph = graph, parkId = NO_PARK),
                )
            } else {
                navController.navigate(
                    HomeDestination.SelectParkList.createRoute(
                        graph = graph,
                        shouldReplaceStack = false,
                    ),
                )
            }
        },
        navigateBack = navController::navigateUp,
        popAddPassBackstack = ::popAddPassStack,
    )
    addOrderDetailsScreen(
        graph = graph,
        navigateToSuccess = { successFlowType, successTitle, homeParkId ->
            navController.navigate(
                PassesDestination.LookUpSuccess.createRoute(
                    graph,
                    successFlowType,
                    successTitle,
                    homeParkId,
                ),
            )
        },
        popAddPassBackstack = ::popAddPassStack,
        navigateBack = navController::navigateUp,
    )
    addLookUpSuccessScreen(
        graph = graph,
        navigateBack = navController::navigateUp,
        popAddPassBackstack = ::popAddPassStack,
    )
}
