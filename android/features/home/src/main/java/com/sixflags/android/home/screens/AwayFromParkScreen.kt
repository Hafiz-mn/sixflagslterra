package com.sixflags.android.home.screens

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ParkCard
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.AddOnsCarousel
import com.sixflags.android.core.ui.components.contentlist.CarouselWidget
import com.sixflags.android.core.ui.components.contentlist.CoasterWidget
import com.sixflags.android.core.ui.components.contentlist.ContentFooterWidget
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.contentlist.EventsCarousel
import com.sixflags.android.core.ui.components.contentlist.MyPassesWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsHeader
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.immutableListOf
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.launchUrl
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.rememberLocationPermissionState
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.home.R
import com.sixflags.android.home.components.HomeCollapsedToolbar
import com.sixflags.android.home.components.SelectParkCard
import com.sixflags.android.home.components.TicketPassesWidget
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.AnalyticsKeys.ORIGIN_HOME
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.ParkSelected
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.SelectParkListViewed
import com.sixflags.kmp.core.ui.analytics.events.ParkKeys.ORIGIN_HOME_CAROUSEL
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.ORIGIN_MY_PASSES
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.home.presentation.awayfrompark.AwayFromParkViewModel
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.DismissLocationBanner
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ExplorePark
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.RefreshLocationPermissions
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkAction.ReloadContent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.CoasterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.EventsComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.FooterComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.ParksRowComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.SelectParkComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.awayfrompark.model.AwayFromParkState
import com.sixflags.kmp.home.presentation.awayfrompark.model.ParkUiModel
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks
import org.koin.androidx.compose.get

@Suppress("LongMethod")
@Composable
fun AwayFromParkScreen(
    viewModel: AwayFromParkViewModel,
    navigateToSelectPark: () -> Unit,
    navigateToScanPass: () -> Unit,
    navigateToMyPasses: () -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToBuyPasses: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    var shouldRefreshContent by rememberSaveable { mutableStateOf(false) }
    val locationPermState by rememberLocationPermissionState(screenName = SCREEN_NAME)
    ObserveLifecycleEvents(
        onResume = {
            if (shouldRefreshContent) {
                shouldRefreshContent = false
                viewModel.onViewAction(RefreshLocationPermissions)
            }
        },
    )

    Screen {
        AwayFromParkScreenContent(
            state = state,
            listState = listState,
            toolbarState = toolbarState,
            openParkHome = { parkId ->
                viewModel.onViewAction(ExplorePark(parkId))
            },
            navigateToSafariWeb = {
                context.launchUrl(state.safariAdventureUrl)
            },
            openMyPasses = navigateToMyPasses,
            openSelectPark = navigateToSelectPark,
            openScanPass = navigateToScanPass,
            openPasses = navigateToMyPasses,
            openAddOn = { addon ->
                navigateToWebView(context, addon.url)
            },
            openLocationPermission = {
                shouldRefreshContent = true
                locationPermState.launchRequest()
            },
            closeLocationDialog = {
                viewModel.onViewAction(DismissLocationBanner)
            },
            viewEventDetail = { uiModel ->
                navigateToWebView(context, uiModel.url.orEmpty())
            },
            reloadContent = { id ->
                viewModel.onViewAction(ReloadContent(id))
            },
            openUrl = { url ->
                navigateToWebView(context, url)
            },
            buyAnotherPass = navigateToBuyPasses,
        )
        HomeCollapsedToolbar(
            state = toolbarState,
            onNavigationClick = toggleNavDrawer,
            onChatClick = navigateToMyPasses,
            titleContent = {
                SixflagsText.Button(
                    text = stringResource(id = R.string.General_AppName),
                    textColor = ColorPrimary,
                    textAlign = Center,
                    textSize = TextSizeMedium,
                )
            },
            backgroundColor = White,
            showChatCta = false,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("LongMethod", "LongParameterList", "detekt:UnusedParameter")
@Composable
private fun AwayFromParkScreenContent(
    state: AwayFromParkState,
    listState: LazyListState,
    toolbarState: CollapsedToolbarState,
    openParkHome: (Int) -> Unit, // Navigate to a park home screen
    openMyPasses: () -> Unit, // Navigate to my tickets screen
    openSelectPark: () -> Unit, // Navigate to select park screen
    openScanPass: () -> Unit, // Navigate to add ticket screen
    openPasses: () -> Unit, // Navigate to available tickets
    viewEventDetail: (EventUiModel) -> Unit, // Open event detail in web view
    reloadContent: (contentId: String) -> Unit,
    navigateToSafariWeb: () -> Unit,
    openAddOn: (AddOnUiModel) -> Unit,
    openLocationPermission: () -> Unit,
    closeLocationDialog: () -> Unit,
    openUrl: (String) -> Unit,
    buyAnotherPass: () -> Unit,
) {
    val analyticsHandler: AnalyticsHandler = get()
    LazyColumn(
        state = listState,
        contentPadding =
        PaddingValues(
            top = toolbarState.height,
        ),
    ) {
        item {
            SixflagsHeader(
                titleText = stringResource(id = R.string.General_AppName),
                captionText = stringResource(id = R.string.AwayFromPark_Header_Caption).uppercase(),
                showTicketCta = false,
                onTicketCtaClicked = openScanPass,
                isInverted = true,
            )
        }
        itemsIndexed(state.contentItems) { index, contentItem ->
            val showLocationBanner = index == 0 && state.showEnableLocation
            when (contentItem) {
                is TicketPassComponent -> {
                    TicketPassesWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onClick = buyAnotherPass,
                        showLocationBanner = showLocationBanner,
                        onLocationBannerClick = openLocationPermission,
                        onLocationCancelClick = closeLocationDialog,
                    )
                }

                is AddOnsRowComponent -> {
                    AddOnsCarousel(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        addOns = contentItem.addOns.toImmutableList(),
                        titleText = contentItem.title,
                        captionText = contentItem.caption,
                        onAddOnClick = openAddOn,
                        onSpeedyClick = { },
                        onSeeAllClick = { openUrl(contentItem.storeUrl) },
                    )
                }

                is CoasterComponent -> CoasterWidget()
                is FooterComponent -> {
                    ContentFooterWidget(
                        isStartBlock = contentItem.isStartBlock,
                        onLinkClicked = openUrl,
                        accessibilityLinks = state.accessibilityLinks,
                    )
                }

                is MyPassesComponent -> {
                    MyPassesWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        passCount = contentItem.passCount,
                        onClick = {
                            analyticsHandler.logEvent(
                                PassesEvents.MyPassedViewed(
                                    origin = ORIGIN_MY_PASSES,
                                    passCount = contentItem.passCount,
                                ),
                            )
                            openMyPasses()
                        },
                        upgradePass = { openUrl(contentItem.upgradePassUrl) },
                        buyAnotherPass = buyAnotherPass,
                    )
                }

                is ParksRowComponent -> {
                    ParksRowWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        parks = contentItem.parks.toImmutableList(),
                        titleText = contentItem.title,
                        captionText = contentItem.caption,
                        showSeeAllCta = contentItem.showSeeAllCta,
                        onExploreParkClick = openParkHome,
                        showLocationBanner = showLocationBanner,
                        onLocationBannerClick = openLocationPermission,
                        onLocationCancelClick = closeLocationDialog,
                        onSeeAllClicked = openSelectPark,
                        analyticsHandler = analyticsHandler,
                        navigateToSafariWeb = navigateToSafariWeb,
                    )
                }

                is SelectParkComponent -> {
                    SelectParkWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onClick = {
                            analyticsHandler.logEvent(
                                SelectParkListViewed(origin = ORIGIN_HOME),
                            )
                            openSelectPark()
                        },
                    )
                }

                is EventsComponent -> {
                    EventsCarousel(
                        modifier =
                        Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        isAwayFromPark = true,
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onViewEvent = viewEventDetail,
                        reloadContent = { reloadContent(contentItem.id) },
                        onSeeAllClick = {},
                        openGamingHouse = {}, // Use cannot navigate to gaming house from away from park
                    )
                }
            }
            if (contentItem.isEndBlock && index != state.contentItems.lastIndex) {
                VerticalSpacer(size = OneDp)
            }
        }

        // Adding this white container as a list item to append some white space to bottom
        // of list to handle Navigation Bar insets. This is required because the underlying
        // screen background is dark blue
        item {
            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(bottom = NavigationBarHeight)
                    .windowInsetsPadding(WindowInsets.navigationBars),
            )
        }
    }
}

@Suppress("LongParameterList")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ParksRowWidget(
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    parks: ImmutableList<ParkUiModel>,
    titleText: String,
    captionText: String,
    showSeeAllCta: Boolean,
    onExploreParkClick: (Int) -> Unit,
    showLocationBanner: Boolean,
    onLocationBannerClick: () -> Unit,
    onLocationCancelClick: () -> Unit,
    onSeeAllClicked: () -> Unit,
    analyticsHandler: AnalyticsHandler,
    navigateToSafariWeb: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        titleText = titleText,
        captionText = captionText,
        showSeeAll = showSeeAllCta,
        showLocationBanner = showLocationBanner,
        onLocationBannerClick = onLocationBannerClick,
        onLocationCancelClick = onLocationCancelClick,
        onSeeAllClicked = onSeeAllClicked,
    ) {
        CarouselWidget(
            pagerState =
            rememberPagerState {
                parks.count()
            },
            pageCount = parks.count(),
            contentPadding =
            PaddingValues(
                top = SpacingNormal,
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = SpacingNormal,
            ),
        ) { pageIndex ->
            val park = parks[pageIndex]
            ParkCard(
                park = park,
                onExplorePark = {
                    analyticsHandler.logEvent(
                        ParkSelected(
                            origin = ORIGIN_HOME_CAROUSEL,
                            parkId = park.parkId,
                            parkName = park.name,
                        ),
                    )
                    if (park.parkId == SAFARI_PARK_ID) {
                        navigateToSafariWeb()
                    } else {
                        onExploreParkClick(park.parkId)
                    }
                },
            )
        }
    }
}

@Composable
private fun SelectParkWidget(
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    onClick: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        titleText = stringResource(id = R.string.AwayFromPark_SelectPark_Heading),
    ) { contentPadding ->
        SelectParkCard(
            modifier = Modifier.padding(contentPadding),
            onClick = onClick,
        )
    }
}

@Preview
@Composable
private fun ParksRowWidget_Preview() {
    val park =
        ParkUiModel(
            parkId = 1,
            name = "Six Flags Over Texas",
            state = "Arlington",
            isOpen = true,
            openTimeText = "10:00 - 18:00",
            locationText = "90 Miles away • Jackson, NJ",
            showMap = false,
            latitude = 0.0,
            longitude = 0.0,
            parkImageUrl = "",
            isPassAvailable = true,
            accessibilityLinks = AccessibilityLinks("", emptyList()),
        )
    ParksRowWidget(
        isStartBlock = true,
        isEndBlock = true,
        parks = immutableListOf(park),
        titleText = "Your Park",
        captionText = "Find out more about it",
        showSeeAllCta = false,
        onExploreParkClick = {},
        showLocationBanner = false,
        onLocationBannerClick = {},
        onSeeAllClicked = {},
        onLocationCancelClick = {},
        analyticsHandler = AnalyticsHandler(emptyList()),
        navigateToSafariWeb = {},
    )
}

private const val SCREEN_NAME = "Away from Park Screen"
private const val SAFARI_PARK_ID = 49
