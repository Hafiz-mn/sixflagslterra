package com.sixflags.android.landing.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.landing.screens.OnboardingScreen
import com.sixflags.android.landing.screens.PlaceholderScreen
import com.sixflags.android.landing.screens.SplashScreen
import com.sixflags.kmp.auth.presentation.onboarding.OnboardingViewModel
import com.sixflags.kmp.auth.presentation.splash.SplashLoadingViewModel
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel

sealed class LandingDestination {
    object Placeholder : Destination("placeholder")
    object Splash : Destination("splash")
    object Onboarding : Destination("onboarding")
}

fun NavGraphBuilder.addPlaceholderScreen() {
    composable(route = LandingDestination.Placeholder.route) {
        PlaceholderScreen()
    }
}

fun NavGraphBuilder.addSplashScreen(graph: Graph) {
    composable(route = LandingDestination.Splash.createRoute(graph)) {
        val viewModel: SplashLoadingViewModel by it.salientViewModel()
        SplashScreen(viewModel = viewModel)
    }
}

fun NavGraphBuilder.addOnboardingScreen(
    graph: Graph,
    analyticsHandler: AnalyticsHandler,
) {
    composable(route = LandingDestination.Onboarding.createRoute(graph)) { navEntry ->
        val viewModel: OnboardingViewModel by navEntry.salientViewModel()
        OnboardingScreen(
            viewModel = viewModel,
            analyticsHandler = analyticsHandler,
        )
    }
}
