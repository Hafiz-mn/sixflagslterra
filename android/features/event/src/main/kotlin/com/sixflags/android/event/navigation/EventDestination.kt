package com.sixflags.android.event.navigation

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.event.screens.EventListScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.event.presentation.eventlist.EventListViewModel

sealed class EventDestination {
    object EventList : Destination("event-list")
}

fun NavGraphBuilder.addEventListScreen(
    graph: Graph,
    navController: NavController,
    hasBottomNav: Boolean,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToGamingHouse: () -> Unit,
) {
    composable(
        route = EventDestination.EventList.createRoute(graph),
    ) {
        val viewModel: EventListViewModel by it.salientViewModel()
        val context = LocalContext.current
        toggleBottomNav(hasBottomNav)
        setStatusBarColors(isDarkIcons = true)
        EventListScreen(
            viewModel = viewModel,
            navigateBack = navController::navigateUp,
            navigateToGamingHouse = navigateToGamingHouse,
            navigateToEventDetails = { url ->
                navigateToWebView(context, url)
            },
        )
    }
}
