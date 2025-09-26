package com.sixflags.android.show.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.show.navigation.ShowArgs.SHOW_ID
import com.sixflags.android.show.screens.ShowDetailScreen
import com.sixflags.android.show.screens.ShowListScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.show.presentation.showdetail.ShowDetailViewModel
import com.sixflags.kmp.show.presentation.showlist.ShowListViewModel

sealed class ShowDestination {
    object ShowList : Destination("show-list")

    object ShowDetail : Destination("show-detail/{$SHOW_ID}") {
        fun createRoute(graph: Graph, showId: Int): String {
            return "${graph.route}/show-detail/$showId"
        }
    }
}

private object ShowArgs {
    const val SHOW_ID = "showId"
}

fun NavGraphBuilder.addShowListScreen(
    graph: Graph,
    navController: NavController,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
) {
    composable(
        route = ShowDestination.ShowList.createRoute(graph),
    ) {
        val viewModel: ShowListViewModel by it.salientViewModel()
        toggleBottomNav(hasBottomNav)
        setStatusBarColors(isDarkIcons = true)
        ShowListScreen(
            viewModel = viewModel,
            navigateBack = navController::navigateUp,
            navigateToShowDetails = { showId ->
                navController.navigate(ShowDestination.ShowDetail.createRoute(graph, showId))
            },
        )
    }
}

fun NavGraphBuilder.addShowDetailScreen(
    graph: Graph,
    navController: NavController,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToMap: () -> Unit,
) {
    composable(
        route = ShowDestination.ShowDetail.createRoute(graph),
        arguments =
        listOf(
            navArgument(SHOW_ID) {
                type = NavType.IntType
            },
        ),
    ) { navEntry ->
        val viewModel: ShowDetailViewModel by navEntry.salientViewModel(
            ShowDetailViewModel.Args(
                showId = navEntry.argument(SHOW_ID),
            ),
        )
        toggleBottomNav(hasBottomNav)
        ShowDetailScreen(
            viewModel = viewModel,
            navigateToMap = navigateToMap,
            navigateBack = navController::navigateUp,
        )
    }
}
