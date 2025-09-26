package com.sixflags.android.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.deeplinks.DeepLinkRouter.createDeepLinkRoute
import com.sixflags.android.deeplinks.model.DeepLink
import com.sixflags.android.deeplinks.model.DeepLinkType.APP_LINK
import com.sixflags.android.deeplinks.model.DeepLinkType.WEB_LINK
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.landing.navigation.LandingDestination
import com.sixflags.android.landing.navigation.addPlaceholderScreen
import com.sixflags.android.navigation.graphs.AwayFromParkGraph
import com.sixflags.android.navigation.graphs.LandingGraph
import com.sixflags.android.navigation.graphs.ParkHomeGraph
import com.sixflags.android.navigation.graphs.addAwayFromParkGraph
import com.sixflags.android.navigation.graphs.addDiningGraph
import com.sixflags.android.navigation.graphs.addLandingGraph
import com.sixflags.android.navigation.graphs.addMapGraph
import com.sixflags.android.navigation.graphs.addParkHomeGraph
import com.sixflags.android.navigation.graphs.addPassesGraph
import com.sixflags.android.navigation.graphs.addRideGraph
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkHandler
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.None
import com.sixflags.kmp.core.ui.model.RootDestination.Onboarding
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestination.Splash
import kotlinx.coroutines.delay
import org.koin.androidx.compose.get

@Suppress("LongMethod")
@Composable
internal fun MainNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    rootDestination: RootDestination,
    toggleBottomNav: (Boolean) -> Unit,
    toggleNavDrawer: () -> Unit,
    deeplink: DeepLink?,
) {
    val context = LocalContext.current
    val analyticsHandler: AnalyticsHandler = get()

    val rootGraph = when (rootDestination) {
        Splash, Onboarding -> LandingGraph
        AwayFromPark -> AwayFromParkGraph
        is ParkHome -> ParkHomeGraph
        None -> object : Graph("") {}
    }

    val rootGraphRoute = when (rootDestination) {
        Splash, Onboarding -> LandingGraph.route
        AwayFromPark -> AwayFromParkGraph.route
        is ParkHome -> ParkHomeGraph.route
        None -> LandingDestination.Placeholder.route
    }

    LaunchedEffect(rootDestination) {
        navigateToRootDestination(
            rootDestination = rootDestination,
            navController = navController,
        )
    }

    LaunchedEffect(deeplink, rootDestination) {
        if (deeplink != null) {
            // Delay required to ensure the root stack has been composed
            // before we trigger the deep link navigation
            delay(DEEP_LINK_DELAY)
            handleDeepLink(
                context = context,
                deeplink = deeplink,
                rootDestination = rootDestination,
                navController = navController,
                rootGraph = rootGraph,
            )
        }
    }

    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = rootGraphRoute,
    ) {
        addPlaceholderScreen()
        addLandingGraph(
            analyticsHandler = analyticsHandler,
        )
        addAwayFromParkGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
            analyticsHandler = analyticsHandler,
        )
        addParkHomeGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
            analyticsHandler = analyticsHandler,
        )
        addRideGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addPassesGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addMapGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
        addDiningGraph(
            navController = navController,
            toggleBottomNav = toggleBottomNav,
            toggleNavDrawer = toggleNavDrawer,
        )
    }
}

private fun handleDeepLink(
    context: Context,
    deeplink: DeepLink,
    rootDestination: RootDestination,
    navController: NavHostController,
    rootGraph: Graph,
) {
    when (deeplink.type) {
        WEB_LINK -> {
            deeplink.url?.let { context.launchUrl(it) }
        }

        APP_LINK -> {
            if (rootDestination is AwayFromPark || rootDestination is ParkHome) {
                deeplink.url?.let {
                    navigateToDeepLink(
                        deeplink = it,
                        rootDestination = rootDestination,
                        navController = navController,
                        rootGraph = rootGraph,
                    )
                }
            }
        }
    }
}

private fun navigateToRootDestination(
    rootDestination: RootDestination,
    navController: NavHostController,
) {
    when (rootDestination) {
        Onboarding -> {
            with(navController) {
                backQueue.clear()
                navigate(LandingDestination.Onboarding.createRoute(LandingGraph))
            }
        }

        AwayFromPark -> {
            with(navController) {
                backQueue.clear()
                navigate(AwayFromParkGraph.route)
            }
        }

        is ParkHome -> {
            with(navController) {
                backQueue.clear()
                navigate(HomeDestination.ParkHome.createRoute(ParkHomeGraph))
            }
        }

        else -> {}
    }
}

private fun navigateToDeepLink(
    deeplink: String,
    rootDestination: RootDestination,
    navController: NavHostController,
    rootGraph: Graph,
) {
    val deepLinkRoute = createDeepLinkRoute(deeplink)
    if (rootDestination == AwayFromPark) {
        if (deepLinkRoute.parkId != null) {
            DeepLinkHandler().setSelectedPark(deepLinkRoute.parkId)
            /**
             * In order to maintain an accurate back-stack: Stack `ParkHome` on top of
             * `AwayFromPark` and then on `ParkHome`, navigate to the relevant bottom
             * tab based on the deep link's route.
             */
            navController.navigate(HomeDestination.ParkHome.createRoute(rootGraph))
            navController.navigateBottomTab(deepLinkRoute.tab)
        }

        /**
         * Navigate to each screen leading down to the required screen
         * in order to ensure an accurate back-stack for the user.
         */
        deepLinkRoute.routes.forEach { route ->
            navController.navigate(route)
        }
    } else {
        if (deepLinkRoute.parkId != null) {
            DeepLinkHandler().setSelectedPark(deepLinkRoute.parkId)
        }

        /**
         * We're on `ParkHome` and that has a bottom navigation!
         * Navigate to the relevant bottom tab based on the deep link's route.
         */
        navController.navigateBottomTab(deepLinkRoute.tab)

        /**
         * Navigate to each screen leading down to the required screen
         * in order to ensure an accurate back-stack for the user.
         */
        deepLinkRoute.routes.forEach { route ->
            navController.navigate(route)
        }
    }
}

private const val DEEP_LINK_DELAY = 100L
