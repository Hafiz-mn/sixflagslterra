package com.sixflags.android.navigation.graphs

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.landing.navigation.LandingDestination
import com.sixflags.android.landing.navigation.addOnboardingScreen
import com.sixflags.android.landing.navigation.addSplashScreen
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler

object LandingGraph : Graph("landing")

fun NavGraphBuilder.addLandingGraph(
    graph: Graph = LandingGraph,
    analyticsHandler: AnalyticsHandler,
) {
    navigation(
        route = graph.route,
        startDestination = LandingDestination.Splash.createRoute(graph),
    ) {
        addSplashScreen(graph = graph)
        addOnboardingScreen(graph = graph, analyticsHandler = analyticsHandler)
    }
}
