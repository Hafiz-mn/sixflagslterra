package com.sixflags.android.map.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.map.screens.AttractionMapScreen
import com.sixflags.android.map.screens.FiltersScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.map.presentation.filters.FiltersViewModel
import com.sixflags.kmp.map.presentation.map.AttractionMapViewModel

sealed class MapDestination {
    object Map : Destination("map")

    object Filters : Destination("filters")
}

fun NavGraphBuilder.addMapScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
) {
    composable(
        route = MapDestination.Map.createRoute(graph),
    ) {
        val viewModel: AttractionMapViewModel by it.salientViewModel()
        toggleBottomNav(hasBottomNav)
        AttractionMapScreen(viewModel, navigateBack = {})
    }
}

fun NavGraphBuilder.addFiltersScreen(
    graph: Graph,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(
        route = MapDestination.Filters.createRoute(graph),
    ) {
        val viewModel: FiltersViewModel by it.salientViewModel()
        toggleBottomNav(hasBottomNav)
        FiltersScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
        )
    }
}
