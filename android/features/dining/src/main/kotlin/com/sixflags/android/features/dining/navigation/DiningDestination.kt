package com.sixflags.android.features.dining.navigation

import android.content.Context
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType.Companion.BoolType
import androidx.navigation.NavType.Companion.IntType
import androidx.navigation.NavType.Companion.StringType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.components.SixFlagsWebView
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.features.dining.navigation.MenuItemArgs.BAG_LINE_ID
import com.sixflags.android.features.dining.navigation.MenuItemArgs.ITEM_ID
import com.sixflags.android.features.dining.navigation.RestaurantMenuArgs.IS_INSIDE_PARK
import com.sixflags.android.features.dining.navigation.RestaurantMenuArgs.ORDER_ID
import com.sixflags.android.features.dining.navigation.RestaurantMenuArgs.RESTAURANT_ID
import com.sixflags.android.features.dining.navigation.RestaurantMenuArgs.RESTAURANT_URL
import com.sixflags.android.features.dining.screens.BagScreen
import com.sixflags.android.features.dining.screens.ConfirmFoodOrderScreen
import com.sixflags.android.features.dining.screens.DiningPassScreen
import com.sixflags.android.features.dining.screens.FoodOrderDetailScreen
import com.sixflags.android.features.dining.screens.FoodOrderListScreen
import com.sixflags.android.features.dining.screens.FoodOrderResultScreen
import com.sixflags.android.features.dining.screens.MenuItemScreen
import com.sixflags.android.features.dining.screens.RestaurantListScreen
import com.sixflags.android.features.dining.screens.RestaurantMenuScreen
import com.sixflags.android.features.dining.screens.SelectDiningPassScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.dining.presentation.bag.BagViewModel
import com.sixflags.kmp.dining.presentation.confirmation.ConfirmFoodOrderViewModel
import com.sixflags.kmp.dining.presentation.diningpass.ApplyCreditViewModel
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassViewModel
import com.sixflags.kmp.dining.presentation.menu.RestaurantMenuViewModel
import com.sixflags.kmp.dining.presentation.menuitem.CustomizeItemViewModel
import com.sixflags.kmp.dining.presentation.menuitem.MenuItemViewModel
import com.sixflags.kmp.dining.presentation.orderresult.FoodOrderResultViewModel
import com.sixflags.kmp.dining.presentation.orders.detail.FoodOrderDetailViewModel
import com.sixflags.kmp.dining.presentation.orders.list.FoodOrderListViewModel
import com.sixflags.kmp.dining.presentation.restaurants.RestaurantListViewModel

@Suppress("MaxLineLength")
sealed class DiningDestination {
    object RestaurantList : Destination("restaurant-list")

    object RestaurantMenu : Destination("restaurant-menu/{$RESTAURANT_ID}") {
        fun createRoute(graph: Graph, restaurantId: Int): String {
            return "${graph.route}/restaurant-menu/$restaurantId"
        }
    }

    object RestaurantMenuWebView :
        Destination("restaurant-menu-web-view?$RESTAURANT_URL={$RESTAURANT_URL}&${IS_INSIDE_PARK}={$IS_INSIDE_PARK}") {
        fun createRoute(graph: Graph, restaurantUrl: String, isInsidePark: Boolean): String {
            return "${graph.route}/restaurant-menu-web-view?$RESTAURANT_URL=$restaurantUrl&$IS_INSIDE_PARK=$isInsidePark"
        }
    }

    object MenuItem : Destination("menu-item?$ITEM_ID={$ITEM_ID}&$BAG_LINE_ID={$BAG_LINE_ID}") {
        fun createRoute(graph: Graph, itemId: String, bagLineId: String? = null): String {
            return "${graph.route}/menu-item?$ITEM_ID=$itemId&$BAG_LINE_ID=$bagLineId"
        }
    }

    object Bag : Destination("bag/{$RESTAURANT_ID}") {
        fun createRoute(graph: Graph, restaurantId: Int): String {
            return "${graph.route}/bag/$restaurantId"
        }
    }

    object ConfirmFoodOrder : Destination("confirm-food-order/{$RESTAURANT_ID}") {
        fun createRoute(graph: Graph, restaurantId: Int): String {
            return "${graph.route}/confirm-food-order/$restaurantId"
        }
    }

    object FoodOrderResult : Destination(
        route = "food-order-result?$RESTAURANT_ID={$RESTAURANT_ID}&$ORDER_ID={$ORDER_ID}",
    ) {
        fun createRoute(graph: Graph, restaurantId: Int, orderId: String?): String {
            return "${graph.route}/food-order-result?$RESTAURANT_ID=$restaurantId&$ORDER_ID=$orderId"
        }
    }

    object FoodOrderList : Destination(route = "food-order-list")

    object FoodOrderDetail : Destination("food-order-detail/{$ORDER_ID}") {
        fun createRoute(graph: Graph, orderId: String): String {
            return "${graph.route}/food-order-detail/$orderId"
        }
    }

    object DiningPass : Destination("dining-pass")

    object SelectDiningPass : Destination("select-dining-pass")
}

private object RestaurantMenuArgs {
    const val RESTAURANT_ID = "restaurantId"
    const val RESTAURANT_URL = "restaurantUrl"
    const val IS_INSIDE_PARK = "isInsidePark"
    const val ORDER_ID = "orderId"
    const val PAYMENT_TYPE = "paymentType"
}

fun NavGraphBuilder.addRestaurantListScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToRestaurant: (Context, Int, Boolean, Boolean) -> Unit,
    navigateToMap: () -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToOrders: () -> Unit,
    navigateToOrderDetail: (String) -> Unit,
    openWebView: (Context, String) -> Unit,
) {
    composable(
        route = DiningDestination.RestaurantList.createRoute(graph),
    ) { navEntry ->
        val viewModel: RestaurantListViewModel by navEntry.salientViewModel()

        setStatusBarColors(isDarkIcons = false)
        toggleBottomNav(hasBottomNav)
        RestaurantListScreen(
            viewModel = viewModel,
            navigateToRestaurant = navigateToRestaurant,
            toggleNavDrawer = toggleNavDrawer,
            navigateToMap = navigateToMap,
            navigateToOrders = navigateToOrders,
            navigateToOrderDetail = navigateToOrderDetail,
            openWebView = openWebView,
        )
    }
}

fun NavGraphBuilder.addRestaurantMenuScreen(
    graph: Graph,
    isParkHome: Boolean = true,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToMenuItem: (itemId: String) -> Unit,
    navigateToBag: (Int) -> Unit,
) {
    composable(
        route = DiningDestination.RestaurantMenu.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = RESTAURANT_ID) { type = IntType },
        ),
    ) { navEntry ->
        val restaurantId: Int = navEntry.argument(RESTAURANT_ID)
        val viewModel: RestaurantMenuViewModel by navEntry.salientViewModel(
            RestaurantMenuViewModel.Args(restaurantId),
        )
        setStatusBarColors(isDarkIcons = false)
        toggleBottomNav(false)
        RestaurantMenuScreen(
            isParkHome = isParkHome,
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToMenuItem = navigateToMenuItem,
            navigateToBag = { navigateToBag(restaurantId) },
        )
    }
}

fun NavGraphBuilder.addRestaurantMenuWebView(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = DiningDestination.RestaurantMenuWebView.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = RESTAURANT_URL) { type = StringType },
            navArgument(name = IS_INSIDE_PARK) { type = BoolType },
        ),
    ) { navEntry ->
        val restaurantUrl: String = navEntry.argument(RESTAURANT_URL)
        val isInsidePark: Boolean = navEntry.argument(IS_INSIDE_PARK)
        setStatusBarColors(isDarkIcons = false)
        toggleBottomNav(false)
        var url = "https://sixflags.tunagroup.co/mfo/$restaurantUrl/web-view"
        if (isInsidePark.not()) {
            url = url.plus("?view_menu=1")
        }
        SixFlagsWebView(url = url, navigateBack = navigateBack)
    }
}

private object MenuItemArgs {
    const val ITEM_ID = "itemId"
    const val BAG_LINE_ID = "bagLineId"
}

fun NavGraphBuilder.addMenuItemScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = DiningDestination.MenuItem.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = ITEM_ID) { type = StringType },
            navArgument(name = BAG_LINE_ID) {
                type = StringType
                nullable = true
                defaultValue = null
            },
        ),
    ) { navEntry ->
        val itemId: String = navEntry.argument(ITEM_ID)
        val bagLineId: String? = navEntry.arguments?.getString(BAG_LINE_ID, null)
        val viewModel: MenuItemViewModel by navEntry.salientViewModel(
            MenuItemViewModel.Args(
                itemId = itemId,
                // Bit of a workaround that a nullable navigation param is being parsed as "null" string.
                bagLineId = if (bagLineId != null && bagLineId != "null") bagLineId else null,
            ),
        )
        val customizeViewModel: CustomizeItemViewModel by navEntry.salientViewModel(
            CustomizeItemViewModel.Args(itemId),
        )
        toggleBottomNav(hasBottomNav)
        MenuItemScreen(
            viewModel = viewModel,
            customizeViewModel = customizeViewModel,
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addBagScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToConfirmOrder: (restaurantId: Int) -> Unit,
    navigateBack: () -> Unit,
    editBagItem: (itemId: String, bagLineId: String) -> Unit,
    navigateToDiningPass: () -> Unit,
) {
    composable(
        route = DiningDestination.Bag.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = RESTAURANT_ID) { type = IntType },
        ),
    ) { navEntry ->
        val restaurantId: Int = navEntry.argument(RESTAURANT_ID)
        val viewModel: BagViewModel by navEntry.salientViewModel(
            BagViewModel.Args(restaurantId),
        )
        toggleBottomNav(false)
        BagScreen(
            viewModel = viewModel,
            navigateToConfirmOrder = { navigateToConfirmOrder(restaurantId) },
            navigateBack = navigateBack,
            editBagItem = editBagItem,
            applyAllSeasonDining = navigateToDiningPass,
        )
    }
}

fun NavGraphBuilder.addConfirmFoodOrderScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToOrderResult: (restaurantId: Int, orderId: String?) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = DiningDestination.ConfirmFoodOrder.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = RESTAURANT_ID) { type = IntType },
        ),
    ) { navEntry ->
        val restaurantId: Int = navEntry.argument(RESTAURANT_ID)
        val viewModel: ConfirmFoodOrderViewModel by navEntry.salientViewModel(
            ConfirmFoodOrderViewModel.Args(restaurantId),
        )
        toggleBottomNav(false)
        ConfirmFoodOrderScreen(
            viewModel = viewModel,
            navigateToOrderResult = { orderId -> navigateToOrderResult(restaurantId, orderId) },
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addFoodOrderResultScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToMap: () -> Unit,
    navigateToOrderDetail: (String) -> Unit,
) {
    composable(
        route = DiningDestination.FoodOrderResult.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = RESTAURANT_ID) { type = IntType },
            navArgument(name = ORDER_ID) {
                type = StringType
                nullable = true
            },
        ),
    ) { navEntry ->
        val orderId = navEntry.arguments?.getString(ORDER_ID, null)
        val viewModel: FoodOrderResultViewModel by navEntry.salientViewModel(
            FoodOrderResultViewModel.Args(
                restaurantId = navEntry.argument(RESTAURANT_ID),
                orderId = if (orderId == "null") null else orderId,
            ),
        )
        toggleBottomNav(false)
        FoodOrderResultScreen(
            viewModel = viewModel,
            navigateToMap = navigateToMap,
            closeScreen = navigateBack,
            navigateToDetail = navigateToOrderDetail,
        )
    }
}

fun NavGraphBuilder.addFoodOrderListScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToFoodOrderDetail: (orderId: String) -> Unit,
) {
    composable(
        route = DiningDestination.FoodOrderList.createRoute(graph),
    ) {
        val viewModel: FoodOrderListViewModel by it.salientViewModel()
        toggleBottomNav(true)
        FoodOrderListScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            openFoodOrderDetail = navigateToFoodOrderDetail,
        )
    }
}

fun NavGraphBuilder.addFoodOrderDetailScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToMap: () -> Unit,
) {
    composable(
        route = DiningDestination.FoodOrderDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = ORDER_ID) { type = StringType },
        ),
    ) { navEntry ->
        val viewModel: FoodOrderDetailViewModel by navEntry.salientViewModel(
            FoodOrderDetailViewModel.Args(orderId = navEntry.argument(ORDER_ID)),
        )
        toggleBottomNav(false)
        FoodOrderDetailScreen(
            viewModel = viewModel,
            navigateToMap = navigateToMap,
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addDiningPassScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    onDoneClick: () -> Unit,
) {
    composable(
        route = DiningDestination.DiningPass.createRoute(graph),
    ) { navEntry ->
        val viewModel: DiningPassViewModel by navEntry.salientViewModel()
        val creditViewModel: ApplyCreditViewModel by navEntry.salientViewModel()
        toggleBottomNav(false)
        DiningPassScreen(
            viewModel = viewModel,
            creditViewModel = creditViewModel,
            navigateBack = navigateBack,
            onDoneClick = onDoneClick,
        )
    }
}

fun NavGraphBuilder.selectDiningPassScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    doneApplyingPass: () -> Unit,
) {
    composable(
        route = DiningDestination.SelectDiningPass.createRoute(graph),
    ) { navEntry ->
        val viewModel: DiningPassViewModel by navEntry.salientViewModel()
        toggleBottomNav(false)
        SelectDiningPassScreen(viewModel = viewModel, navigateBack, doneApplyingPass)
    }
}
