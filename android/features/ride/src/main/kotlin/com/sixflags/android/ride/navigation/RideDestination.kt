package com.sixflags.android.ride.navigation

import android.content.Context
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.ride.navigation.RideArgs.POP_TO_MAP
import com.sixflags.android.ride.navigation.RideArgs.RIDE_ID
import com.sixflags.android.ride.screens.RideDetailScreen
import com.sixflags.android.ride.screens.RideListScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.ride.presentation.ridedetail.RideDetailViewModel
import com.sixflags.kmp.ride.presentation.ridelist.RideListViewModel

sealed class RideDestination {
    object RideList : Destination("ride-list")

    object RideDetail : Destination("ride-detail/{$RIDE_ID}?$POP_TO_MAP={$POP_TO_MAP}") {
        fun createRoute(
            graph: Graph,
            rideId: Int,
            popToMap: Boolean = false,
        ): String {
            return "${graph.route}/ride-detail/$rideId?$POP_TO_MAP=$popToMap"
        }
    }
}

private object RideArgs {
    const val RIDE_ID = "rideId"
    const val POP_TO_MAP = "popToMap"
}

fun NavGraphBuilder.addRideListScreen(
    graph: Graph,
    isParkHome: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToRideDetails: (rideId: Int) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    composable(
        route = RideDestination.RideList.createRoute(graph),
    ) {
        val viewModel: RideListViewModel by it.salientViewModel()
        toggleBottomNav(isParkHome)
        RideListScreen(
            viewModel = viewModel,
            navigateToRideDetails = navigateToRideDetails,
            navigateToWebView = navigateToWebView,
            toggleNavDrawer = toggleNavDrawer,
        )
    }
}

fun NavGraphBuilder.addRideDetailScreen(
    graph: Graph,
    isParkHome: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    composable(
        route = RideDestination.RideDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(RIDE_ID) {
                type = NavType.IntType
            },
            navArgument(POP_TO_MAP) {
                type = NavType.BoolType
            },
        ),
    ) { navEntry ->
        val viewModel: RideDetailViewModel by navEntry.salientViewModel(
            RideDetailViewModel.Args(
                rideId = navEntry.argument(RIDE_ID),
            ),
        )
        toggleBottomNav(isParkHome)
        RideDetailScreen(
            viewModel = viewModel,
            navigateToMap = if (navEntry.argument(POP_TO_MAP)) navigateBack else navigateToMap,
            navigateBack = navigateBack,
            navigateToWebView = navigateToWebView,
            isParkHome = isParkHome,
        )
    }
}
