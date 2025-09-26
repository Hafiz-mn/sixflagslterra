package com.sixflags.android.retail.navigation

import android.content.Context
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType.Companion.IntType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.retail.navigation.RetailArgs.SHOP_ID
import com.sixflags.android.retail.screens.ShopDetailScreen
import com.sixflags.android.retail.screens.ShopListScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.retail.presentation.shopdetail.ShopDetailViewModel
import com.sixflags.kmp.retail.presentation.shoplist.ShopListViewModel

sealed class RetailDestination {
    object ShopList : Destination("shop-list")

    object ShopDetail : Destination("shop-detail/{$SHOP_ID}") {
        fun createRoute(graph: Graph, shopId: Int): String {
            return "${graph.route}/shop-detail/$shopId"
        }
    }
}

private object RetailArgs {
    const val SHOP_ID = "shopId"
}

fun NavGraphBuilder.addShopListScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToShop: (shopId: Int) -> Unit,
    navigateToMap: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = RetailDestination.ShopList.createRoute(graph),
    ) {
        val viewModel: ShopListViewModel by it.salientViewModel()
        toggleBottomNav(hasBottomNav)
        ShopListScreen(
            viewModel = viewModel,
            navigateToShop = navigateToShop,
            navigateToMap = navigateToMap,
            navigateToWebView = navigateToWebView,
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addShopDetailScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = RetailDestination.ShopDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(SHOP_ID) {
                type = IntType
            },
        ),
    ) { navEntry ->
        val viewModel: ShopDetailViewModel by navEntry.salientViewModel(
            ShopDetailViewModel.Args(
                shopId = navEntry.argument(SHOP_ID),
            ),
        )
        toggleBottomNav(hasBottomNav)
        ShopDetailScreen(
            viewModel = viewModel,
            navigateToMap = navigateToMap,
            navigateBack = navigateBack,
        )
    }
}

/**
 * Extracting as a separate component the screens in this flow are used in ParkHomeGraph.
 */
fun NavGraphBuilder.addRetailScreens(
    graph: Graph,
    navController: NavHostController,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToShop: (shopId: Int) -> Unit,
    navigateToMap: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    addShopListScreen(
        graph = graph,
        navigateBack = navController::navigateUp,
        hasBottomNav = hasBottomNav,
        toggleBottomNav = toggleBottomNav,
        navigateToShop = navigateToShop,
        navigateToMap = navigateToMap,
        navigateToWebView = navigateToWebView,
    )
    addShopDetailScreen(
        graph = graph,
        navigateBack = navController::navigateUp,
        hasBottomNav = hasBottomNav,
        toggleBottomNav = toggleBottomNav,
        navigateToMap = navigateToMap,
    )
}
