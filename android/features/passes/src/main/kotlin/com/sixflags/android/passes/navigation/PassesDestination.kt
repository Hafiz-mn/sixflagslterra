package com.sixflags.android.passes.navigation

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType.Companion.BoolType
import androidx.navigation.NavType.Companion.IntType
import androidx.navigation.NavType.Companion.LongType
import androidx.navigation.NavType.Companion.StringType
import androidx.navigation.NavType.EnumType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.core.UiConstants.NO_PARK
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.components.EditLicensePlateHomeCard
import com.sixflags.android.passes.navigation.PassesArgs.COUPON_CODE
import com.sixflags.android.passes.navigation.PassesArgs.COUPON_TYPE
import com.sixflags.android.passes.navigation.PassesArgs.EMAIL
import com.sixflags.android.passes.navigation.PassesArgs.EXCLUDE_BARCODE
import com.sixflags.android.passes.navigation.PassesArgs.FOLIO_ID
import com.sixflags.android.passes.navigation.PassesArgs.INPUT_ID
import com.sixflags.android.passes.navigation.PassesArgs.IS_AT_PARK
import com.sixflags.android.passes.navigation.PassesArgs.MEDIA_NUMBER
import com.sixflags.android.passes.navigation.PassesArgs.ORDER_NUMBER
import com.sixflags.android.passes.navigation.PassesArgs.PARK_ID
import com.sixflags.android.passes.navigation.PassesArgs.PASS_ID
import com.sixflags.android.passes.navigation.PassesArgs.PHONE
import com.sixflags.android.passes.navigation.PassesArgs.PRODUCT_ID
import com.sixflags.android.passes.navigation.PassesArgs.REDEEMED_COUPON
import com.sixflags.android.passes.navigation.PassesArgs.SUCCESS_FLOW_TYPE
import com.sixflags.android.passes.navigation.PassesArgs.SUCCESS_TITLE
import com.sixflags.android.passes.screens.BuyPassDetailScreen
import com.sixflags.android.passes.screens.BuyPassScreen
import com.sixflags.android.passes.screens.CouponDetailScreen
import com.sixflags.android.passes.screens.CouponsScreen
import com.sixflags.android.passes.screens.GamingPassDetailScreen
import com.sixflags.android.passes.screens.LookUpPassScreen
import com.sixflags.android.passes.screens.LookUpSuccessScreen
import com.sixflags.android.passes.screens.MyPassesScreen
import com.sixflags.android.passes.screens.OrderDetailsScreen
import com.sixflags.android.passes.screens.OrdersScreen
import com.sixflags.android.passes.screens.PassBenefitsScreen
import com.sixflags.android.passes.screens.ScanPassScreen
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.SelectParkListViewed
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.ORIGIN_BUY_PASSES
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.passes.presentation.buypass.detail.BuyPassDetailViewModel
import com.sixflags.kmp.passes.presentation.buypass.list.BuyPassViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponDetailsViewModel
import com.sixflags.kmp.passes.presentation.coupons.CouponsViewModel
import com.sixflags.kmp.passes.presentation.gaming.GamingPassDetailViewModel
import com.sixflags.kmp.passes.presentation.lookup.LookUpPassViewModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.mypasses.MyPassesViewModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.orderdetails.OrderDetailsViewModel
import com.sixflags.kmp.passes.presentation.orders.OrdersViewModel
import com.sixflags.kmp.passes.presentation.passbenefits.PassBenefitsViewModel
import com.sixflags.kmp.passes.presentation.scan.ScanPassViewModel
import com.sixflags.kmp.passes.presentation.success.LookUpSuccessViewModel
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType
import org.koin.androidx.compose.get

sealed class PassesDestination {
    object ScanPass : Destination("scan-pass")

    object LookUpPass : Destination("look-up-pass")

    object Orders : Destination("orders/{$EMAIL}/{$PHONE}") {
        fun createRoute(graph: Graph, email: String, phone: String): String {
            return "${graph.route}/orders/$email/$phone"
        }
    }

    object OrderDetails : Destination("orderdetails/{$ORDER_NUMBER}") {
        fun createRoute(graph: Graph, orderNumber: String): String {
            return "${graph.route}/orderdetails/$orderNumber"
        }
    }

    object LookUpSuccess : Destination("success/{$SUCCESS_FLOW_TYPE}/{$SUCCESS_TITLE}/{$PARK_ID}") {
        fun createRoute(graph: Graph, flowType: SuccessFlowType, successTitle: String, homeParkId: Int): String {
            return "${graph.route}/success/$flowType/$successTitle/$homeParkId"
        }
    }

    object MyPasses : Destination("my-passes/{$IS_AT_PARK}") {
        fun createRoute(graph: Graph, isAtPark: Boolean): String {
            return "${graph.route}/my-passes/$isAtPark"
        }
    }

    object SpeedyPassLicensePlate :
        Destination("speedy-pass-license-plate/{$FOLIO_ID}/{$INPUT_ID}") {
        fun createRoute(graph: Graph, folioId: String, formId: EditLicensePlateInputId): String {
            return "${graph.route}/speedy-pass-license-plate/$folioId/$formId"
        }
    }

    object PassBenefits : Destination("pass-benefits/{$FOLIO_ID}") {
        fun createRoute(graph: Graph, folioId: String): String {
            return "${graph.route}/pass-benefits/$folioId"
        }
    }

    object Coupons : Destination("coupons/{$FOLIO_ID}/{$COUPON_TYPE}/{$MEDIA_NUMBER}/{$PARK_ID}") {
        fun createRoute(
            graph: Graph,
            folioId: String,
            couponType: CouponTypeUiModel,
            mediaNumber: String,
            parkId: Int,
        ): String {
            return "${graph.route}/coupons/$folioId/$couponType/$mediaNumber/$parkId"
        }
    }

    object CouponDetail : Destination(
        "coupon-detail/{$COUPON_CODE}/{$COUPON_TYPE}/{$MEDIA_NUMBER}/{$EXCLUDE_BARCODE}/{$REDEEMED_COUPON}",
    ) {
        fun createRoute(
            graph: Graph,
            couponCode: String,
            couponType: CouponTypeUiModel,
            mediaNumber: String,
            excludeBarcode: Boolean,
            redeemedCoupon: Boolean,
        ): String {
            return "${graph.route}/coupon-detail/$couponCode/$couponType/$mediaNumber/$excludeBarcode/$redeemedCoupon"
        }
    }

    object BuyPass : Destination("buy-pass/{$PARK_ID}") {
        fun createRoute(graph: Graph, parkId: Int): String {
            return "${graph.route}/buy-pass/$parkId"
        }
    }

    object BuyPassDetail : Destination("buy-pass-detail/{$PARK_ID}/{$PRODUCT_ID}") {
        fun createRoute(graph: Graph, parkId: Int, productId: String): String {
            return "${graph.route}/buy-pass-detail/$parkId/$productId"
        }
    }

    object GamingPassDetail : Destination("gaming-pass-detail/{$PASS_ID}") {
        fun createRoute(graph: Graph, passId: Long): String {
            return "${graph.route}/gaming-pass-detail/$passId"
        }
    }
}

private object PassesArgs {
    const val EMAIL = "email"
    const val PHONE = "phone"
    const val ORDER_NUMBER = "orderNumber"
    const val FOLIO_ID = "folioId"
    const val COUPON_TYPE = "couponType"
    const val COUPON_CODE = "couponCode"
    const val MEDIA_NUMBER = "mediaNumber"
    const val SUCCESS_FLOW_TYPE = "successFlowType"
    const val SUCCESS_TITLE = "successTitle"
    const val PARK_ID = "parkId"
    const val IS_AT_PARK = "isAtPark"
    const val PRODUCT_ID = "productId"
    const val PASS_ID = "passId"
    const val INPUT_ID = "inputId"
    const val EXCLUDE_BARCODE = "excludeBarcode"
    const val REDEEMED_COUPON = "redeemedCoupon"
}

fun NavGraphBuilder.addScanPassScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToLookupPass: () -> Unit,
    navigateToSelectPark: () -> Unit,
) {
    composable(
        route = PassesDestination.ScanPass.createRoute(graph),
    ) {
        val viewModel: ScanPassViewModel by it.salientViewModel()
        toggleBottomNav(false)
        ScanPassScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToLookupPass = navigateToLookupPass,
            navigateToSelectPark = navigateToSelectPark,
        )
    }
}

fun NavGraphBuilder.addLookUpPassScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToOrders: (email: String, phone: String) -> Unit,
    popAddPassBackstack: () -> Unit,
) {
    composable(
        route = PassesDestination.LookUpPass.createRoute(graph),
    ) {
        val viewModel: LookUpPassViewModel by it.salientViewModel()
        toggleBottomNav(false)
        LookUpPassScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToOrders = navigateToOrders,
            exitPassLookup = popAddPassBackstack,
        )
    }
}

fun NavGraphBuilder.addOrdersScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToOrderDetail: (orderNumber: String) -> Unit,
    navigateToBuyPass: () -> Unit,
    navigateBack: () -> Unit,
    popAddPassBackstack: () -> Unit,
) {
    composable(
        route = PassesDestination.Orders.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = EMAIL) { type = StringType },
            navArgument(name = PHONE) { type = StringType },
        ),
    ) { navEntry ->
        val viewModel: OrdersViewModel by navEntry.salientViewModel(
            OrdersViewModel.Args(
                email = navEntry.argument(EMAIL),
                phone = navEntry.argument(PHONE),
            ),
        )
        toggleBottomNav(false)
        OrdersScreen(
            viewModel = viewModel,
            navigateToOrderDetails = navigateToOrderDetail,
            navigateToPurchasePass = navigateToBuyPass,
            navigateBack = navigateBack,
            exitPassLookup = popAddPassBackstack,
        )
    }
}

fun NavGraphBuilder.addOrderDetailsScreen(
    graph: Graph,
    navigateToSuccess: (flowType: SuccessFlowType, successTitle: String, homeParkId: Int) -> Unit,
    popAddPassBackstack: () -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = PassesDestination.OrderDetails.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = ORDER_NUMBER) { type = StringType },
        ),
    ) { navEntry ->
        val viewModel: OrderDetailsViewModel by navEntry.salientViewModel(
            OrderDetailsViewModel.Args(
                orderNumber = navEntry.argument(ORDER_NUMBER),
            ),
        )
        OrderDetailsScreen(
            viewModel = viewModel,
            navigateToSuccess = navigateToSuccess,
            exitPassLookup = popAddPassBackstack,
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addLookUpSuccessScreen(
    graph: Graph,
    navigateBack: () -> Unit,
    popAddPassBackstack: () -> Unit,
) {
    composable(
        route = PassesDestination.LookUpSuccess.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = SUCCESS_FLOW_TYPE) {
                type = EnumType(type = SuccessFlowType::class.java)
            },
            navArgument(name = SUCCESS_TITLE) { type = StringType },
            navArgument(name = PARK_ID) { type = IntType },
        ),
    ) { navEntry ->
        val viewModel: LookUpSuccessViewModel by navEntry.salientViewModel(
            LookUpSuccessViewModel.Args(
                flowType = navEntry.argument(SUCCESS_FLOW_TYPE),
                successTitle = navEntry.argument(SUCCESS_TITLE),
                homeParkId = navEntry.argument(PARK_ID),
            ),
        )
        LookUpSuccessScreen(
            viewModel = viewModel,
            addAnotherPass = navigateBack,
            exitPassLookup = popAddPassBackstack,
        )
    }
}

@SuppressLint("UnrememberedGetBackStackEntry")
@Suppress("LongParameterList")
fun NavGraphBuilder.addMyPassesScreen(
    graph: Graph,
    toggleBottomNav: () -> Unit,
    navigateToScanPass: () -> Unit,
    navigateToPassDetail: (String) -> Unit,
    navigateToSelectPark: () -> Unit,
    navigateToBuyPasses: () -> Unit,
    navigateToEditLicensePlate: (folioId: String, inputId: EditLicensePlateInputId) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToGamingPass: (id: Long) -> Unit,
    isParkHome: Boolean,
) {
    composable(
        route = PassesDestination.MyPasses.createRoute(graph),
        arguments =
        listOf(
            navArgument(IS_AT_PARK) {
                type = BoolType
                defaultValue = true
            },
        ),
    ) {
        val analyticsHandler: AnalyticsHandler = get()
        val isAtPark: Boolean = it.argument(IS_AT_PARK)
        val viewModel: MyPassesViewModel by it.salientViewModel(
            MyPassesViewModel.Args(
                folioId = null,
                inputId = null,
            ),
        )
        setStatusBarColors(isDarkIcons = false)
        toggleBottomNav()
        MyPassesScreen(
            viewModel = viewModel,
            navigateToScanPass = navigateToScanPass,
            navigateToPassDetail = navigateToPassDetail,
            navigateToTicketDetail = navigateToGamingPass,
            toggleNavDrawer = toggleNavDrawer,
            navigateToBuyPasses = {
                // If we are not at a park, we need to push the user to the select park flow
                // before navigating to the buy passes screens.
                if (isAtPark) {
                    navigateToBuyPasses()
                } else {
                    analyticsHandler.logEvent(
                        SelectParkListViewed(origin = ORIGIN_BUY_PASSES),
                    )
                    navigateToSelectPark()
                }
            },
            navigateToWebView = navigateToWebView,
            isParkHome = isParkHome,
            navigateToEditLicensePlate = { folioId, inputId ->
                navigateToEditLicensePlate(folioId, inputId)
            },
        )
    }
}

@Suppress("LongMethod")
@SuppressLint("UnrememberedGetBackStackEntry")
fun NavGraphBuilder.addPassEditLicensePlateScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navController: NavController,
) {
    composable(
        route = PassesDestination.SpeedyPassLicensePlate.createRoute(graph),
        arguments =
        listOf(
            navArgument(FOLIO_ID) { type = StringType },
            navArgument(INPUT_ID) { type = EnumType(EditLicensePlateInputId::class.java) },
        ),
    ) {
        val myPassesBackStackEntry =
            remember { navController.getBackStackEntry(PassesDestination.MyPasses.createRoute(graph)) }
        val viewModel: MyPassesViewModel by myPassesBackStackEntry.salientViewModel(
            MyPassesViewModel.Args(
                folioId = myPassesBackStackEntry.argument(FOLIO_ID),
                inputId = myPassesBackStackEntry.argument(INPUT_ID),
            ),
        )
        toggleBottomNav(false)
        EditLicensePlateHomeCard(
            viewModel = viewModel,
            navigationBack = {
                navigateBack()
            },
        )
    }
}

fun NavGraphBuilder.addPassBenefitsScreen(
    graph: Graph,
    isParkHome: Boolean,
    navigateToCouponList: (String, CouponTypeUiModel, String, Int) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToHomeScreen: () -> Unit,
    navigateBack: () -> Unit,
    toggleBottomNav: () -> Unit,
) {
    composable(
        route = PassesDestination.PassBenefits.createRoute(graph),
        arguments =
        listOf(
            navArgument(FOLIO_ID) { type = StringType },
        ),
    ) { navEntry ->
        val viewModel: PassBenefitsViewModel by navEntry.salientViewModel(
            PassBenefitsViewModel.Args(
                folioId = navEntry.argument(FOLIO_ID),
            ),
        )
        toggleBottomNav()
        PassBenefitsScreen(
            viewModel = viewModel,
            navigateToCouponList = navigateToCouponList,
            navigateToWebView = navigateToWebView,
            navigateBack = navigateBack,
            isParkHome = isParkHome,
            navigateToHomeScreen = navigateToHomeScreen,
        )
    }
}

fun NavGraphBuilder.addCouponsScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToCouponDetails: (
        couponCode: String,
        type: CouponTypeUiModel,
        mediaNumber: String,
        excludeBarcode: Boolean,
        isRedeemedCoupon: Boolean,
    ) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = PassesDestination.Coupons.createRoute(graph),
        arguments =
        listOf(
            navArgument(name = FOLIO_ID) { type = StringType },
            navArgument(name = COUPON_TYPE) { type = EnumType(CouponTypeUiModel::class.java) },
            navArgument(name = MEDIA_NUMBER) { type = StringType },
            navArgument(name = PARK_ID) {
                type = IntType
                defaultValue = NO_PARK
            },
        ),
    ) { navEntry ->
        val viewModel: CouponsViewModel by navEntry.salientViewModel(
            CouponsViewModel.Args(
                folioId = navEntry.argument(FOLIO_ID),
                couponType = navEntry.argument(COUPON_TYPE),
                mediaNumber = navEntry.argument(MEDIA_NUMBER),
                parkId = navEntry.argument(PARK_ID),
            ),
        )
        toggleBottomNav(false)
        CouponsScreen(
            viewModel = viewModel,
            navigateToCouponDetails = navigateToCouponDetails,
            navigateBack = navigateBack,
        )
    }
}

fun NavGraphBuilder.addCouponDetailScreen(
    graph: Graph,
    navigateBack: () -> Unit,
    toggleBottomNav: (show: Boolean) -> Unit,
) {
    composable(
        route = PassesDestination.CouponDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(COUPON_CODE) { type = StringType },
            navArgument(MEDIA_NUMBER) { type = StringType },
            navArgument(COUPON_TYPE) { type = EnumType(CouponTypeUiModel::class.java) },
            navArgument(EXCLUDE_BARCODE) {
                type = BoolType
                defaultValue = false
            },
            navArgument(REDEEMED_COUPON) {
                type = BoolType
                defaultValue = false
            },
        ),
    ) { navEntry ->
        val excludeBarcode: Boolean = navEntry.argument(EXCLUDE_BARCODE)
        val isRedeemedCoupon: Boolean = navEntry.argument(REDEEMED_COUPON)
        val viewModel: CouponDetailsViewModel by navEntry.salientViewModel(
            CouponDetailsViewModel.Args(
                couponCode = navEntry.argument(COUPON_CODE),
                mediaNumber = navEntry.argument(MEDIA_NUMBER),
                couponTypeUiModel = navEntry.argument(COUPON_TYPE),
            ),
        )
        toggleBottomNav(false)
        CouponDetailScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            shouldShowBarcode = !excludeBarcode,
            isRedeemedCoupon = isRedeemedCoupon,
        )
    }
}

fun NavGraphBuilder.addBuyPassScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToPassDetail: (parkId: Int, productId: String) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    composable(
        route = PassesDestination.BuyPass.createRoute(graph),
        arguments =
        listOf(
            navArgument(PARK_ID) {
                type = IntType
                defaultValue = NO_PARK
            },
        ),
    ) {
        toggleBottomNav(true)
        val parkId: Int = it.argument(PARK_ID)
        val viewModel: BuyPassViewModel by it.salientViewModel(
            BuyPassViewModel.Args(
                parkId = if (parkId == NO_PARK) null else parkId,
            ),
        )
        BuyPassScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToPassDetail = { productId ->
                navigateToPassDetail(parkId, productId)
            },
            openWebView = navigateToWebView,
        )
    }
}

fun NavGraphBuilder.addBuyPassDetailScreen(
    graph: Graph,
    navigateBack: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    toggleBottomNav: (show: Boolean) -> Unit,
) {
    composable(
        route = PassesDestination.BuyPassDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(PRODUCT_ID) { type = StringType },
            navArgument(PARK_ID) {
                type = IntType
                defaultValue = NO_PARK
            },
        ),
    ) {
        toggleBottomNav(false)
        val parkId: Int = it.argument(PARK_ID)
        val productId: String = it.argument(PRODUCT_ID)
        val viewModel: BuyPassDetailViewModel by it.salientViewModel(
            BuyPassDetailViewModel.Args(
                parkId = if (parkId == NO_PARK) null else parkId,
                selectedProductId = productId,
            ),
        )
        BuyPassDetailScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            openWebView = navigateToWebView,
        )
    }
}

fun NavGraphBuilder.addGamingPassDetailScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = PassesDestination.GamingPassDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(PASS_ID) { type = LongType },
        ),
    ) { navEntry ->
        val id: Long = navEntry.argument(PASS_ID)
        val viewModel: GamingPassDetailViewModel by navEntry.salientViewModel(
            GamingPassDetailViewModel.Args(id),
        )
        toggleBottomNav(false)
        GamingPassDetailScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
        )
    }
}
