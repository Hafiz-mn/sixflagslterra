package com.sixflags.android.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring.DampingRatioLowBouncy
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sixflags.android.BuildConfig
import com.sixflags.android.core.ui.core.UiConstants.NAVIGATION_FADEOUT_DELAY
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_85
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.collectAsEffect
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.SixFlagsTheme
import com.sixflags.android.core.ui.theme.setNavigationBarColors
import com.sixflags.android.deeplinks.model.DeepLink
import com.sixflags.android.home.navigation.HomeDestination
import com.sixflags.android.navigation.BottomNavBar
import com.sixflags.android.navigation.MainNavHost
import com.sixflags.android.navigation.NavigationDrawer
import com.sixflags.android.navigation.graphs.AwayFromParkGraph
import com.sixflags.android.navigation.graphs.RootDestinationSaver
import com.sixflags.android.navigation.navigateBottomTab
import com.sixflags.android.presentation.DrawerState.HIDDEN
import com.sixflags.android.presentation.DrawerState.VISIBLE
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN_BURGER
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.BuyPassesIntent
import com.sixflags.kmp.core.ui.model.RootDestination
import com.sixflags.kmp.core.ui.model.RootDestination.AwayFromPark
import com.sixflags.kmp.core.ui.model.RootDestination.None
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestination.Splash
import com.sixflags.kmp.core.ui.presentation.app.AppViewModel
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction.ShowAwayFromPark
import com.sixflags.kmp.core.ui.presentation.app.model.AppAction.ShowParkHome
import com.sixflags.kmp.core.ui.presentation.app.model.AppState
import kotlinx.coroutines.delay
import org.koin.androidx.compose.get

@Suppress("LongMethod")
@Composable
internal fun MainApp(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel,
    deeplink: DeepLink?,
) {
    val analyticsHandler: AnalyticsHandler = get()
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val (showBottomNav, setShowBottomNav) = rememberSaveable { mutableStateOf(false) }
    val navController = rememberNavController()
    var rootDestination by rememberSaveable(stateSaver = RootDestinationSaver) {
        mutableStateOf(Splash)
    }
    viewModel.rootDestination.collectAsEffect { newDestination ->
        if (newDestination is ParkHome && rootDestination is ParkHome) {
            rootDestination = None
            delay(ROOT_DEST_DELAY)
        } else if (newDestination is AwayFromPark && rootDestination is AwayFromPark) {
            navController.popBackStack()
        }
        rootDestination = newDestination
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val navigationBarColor by animateColorAsState(
        targetValue = if (showBottomNav) White else Transparent,
    )
    val (drawerState, setDrawerState) = rememberSaveable { mutableStateOf(HIDDEN) }
    val drawerOffsetDp = LocalConfiguration.current.screenWidthDp.dp * PERCENT_85
    val navHostOffset by animateDpAsState(
        targetValue = if (drawerState == VISIBLE) drawerOffsetDp else Zero,
        animationSpec = spring(
            dampingRatio = DampingRatioLowBouncy,
            stiffness = StiffnessLow,
        ),
    )
    setNavigationBarColors(isDarkIcons = showBottomNav, backgroundColor = navigationBarColor)
    SixFlagsTheme {
        Scaffold(
            modifier = modifier.background(SixFlagsTheme.colors.primary),
            bottomBar = {
                AnimatedVisibility(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .offset(x = navHostOffset),
                    visible = showBottomNav,
                    enter = expandVertically(
                        animationSpec = bottomBarTween(),
                        expandFrom = Alignment.Top,
                    ) + fadeIn(bottomBarTween()),
                    exit = shrinkVertically(
                        animationSpec = bottomBarTween(),
                        shrinkTowards = Alignment.Top,
                    ) + fadeOut(bottomBarTween()),
                ) {
                    BottomNavBar(
                        isTabSelected = { tab ->
                            currentDestination?.hierarchy?.any { it.route == tab.graph.route } == true
                        },
                        onTabSelected = { tab ->
                            tab.event?.let {
                                analyticsHandler.logEvent(it)
                            }
                            navController.navigateBottomTab(tab)
                        },
                    )
                }
            },
        ) { paddingValues ->
            MainAppContent(
                state = state,
                rootDestination = rootDestination,
                navController = navController,
                paddingValues = paddingValues,
                setShowBottomNav = setShowBottomNav,
                dispatchViewAction = { viewAction -> viewModel.onViewAction(viewAction) },
                navigateToSelectPark = { shouldReplaceStack ->
                    navController.navigate(
                        HomeDestination.SelectParkList.createRoute(
                            graph = AwayFromParkGraph,
                            shouldReplaceStack = shouldReplaceStack,
                        ),
                    )
                },
                drawerState = drawerState,
                setDrawerState = setDrawerState,
                navHostOffset = navHostOffset,
                deeplink = deeplink,
                analyticsHandler = analyticsHandler,
            )
        }
    }
}

@Suppress("LongParameterList", "LongMethod")
@Composable
private fun MainAppContent(
    state: AppState,
    rootDestination: RootDestination,
    navController: NavHostController,
    paddingValues: PaddingValues,
    drawerState: DrawerState,
    setDrawerState: (DrawerState) -> Unit,
    navHostOffset: Dp,
    setShowBottomNav: (Boolean) -> Unit,
    dispatchViewAction: (AppAction) -> Unit,
    navigateToSelectPark: (shouldReplaceStack: Boolean) -> Unit,
    deeplink: DeepLink?,
    analyticsHandler: AnalyticsHandler,
) {
    val context = LocalContext.current

    fun closeDrawer() {
        setDrawerState(HIDDEN)
    }

    if (drawerState == VISIBLE) {
        // Close nav drawer when system back button is pressed
        BackHandler(onBack = ::closeDrawer)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = drawerState == VISIBLE,
            enter = fadeIn(initialAlpha = ONE),
            exit = fadeOut(animationSpec = tween(delayMillis = NAVIGATION_FADEOUT_DELAY)),
        ) {
            NavigationDrawer(
                drawerItems = state.drawerItems.toImmutableList(),
                appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                closeNavDrawer = ::closeDrawer,
                navigateToPark = { parkId ->
                    closeDrawer()
                    dispatchViewAction(ShowParkHome(parkId))
                },
                navigateToAwayFromPark = {
                    closeDrawer()
                    dispatchViewAction(ShowAwayFromPark)
                },
                navigateToSelectPark = {
                    closeDrawer()
                    navigateToSelectPark(true)
                },
                navigateToBuyPass = {
                    analyticsHandler.logEvent(BuyPassesIntent(origin = ORIGIN_BURGER))
                    closeDrawer()
                    navigateToSelectPark(false)
                },
                openPrivacyPolicy = { context.launchUrl(state.privacyPolicyUrl) },
                openTermsOfUse = { context.launchUrl(state.termsOfUsePolicyUrl) },
                giveFeedback = { context.launchUrl(state.feedbackUrl) },
            )
        }
        MainNavHost(
            modifier = Modifier
                .fillMaxHeight()
                .padding(paddingValues)
                .offset(x = navHostOffset),
            navController = navController,
            rootDestination = rootDestination,
            toggleBottomNav = setShowBottomNav,
            toggleNavDrawer = {
                setDrawerState(if (drawerState == HIDDEN) VISIBLE else HIDDEN)
            },
            deeplink = deeplink,
        )
        // A transparent box to handle clicks on the MainNavHost when the drawer state is
        // visible.
        if (drawerState == VISIBLE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = navHostOffset)
                    .clickable(onClick = ::closeDrawer),
            )
        }
    }
}

private fun <T> bottomBarTween() = tween<T>(
    durationMillis = BOTTOM_BAR_ANIMATION_DURATION,
    easing = LinearEasing,
)

private const val ROOT_DEST_DELAY = 100L
private const val BOTTOM_BAR_ANIMATION_DURATION = 180
