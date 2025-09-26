package com.sixflags.android.home.screens

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.PromotionBannerWidget
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SpeedyParkingModal
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.AddOnsCarousel
import com.sixflags.android.core.ui.components.contentlist.CoasterWidget
import com.sixflags.android.core.ui.components.contentlist.ContentFooterWidget
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.contentlist.EventsCarousel
import com.sixflags.android.core.ui.components.contentlist.GamingReservationCarousel
import com.sixflags.android.core.ui.components.contentlist.MobileFoodOrderingCard
import com.sixflags.android.core.ui.components.contentlist.MobileFoodOrderingConstants
import com.sixflags.android.core.ui.components.contentlist.MyPassesWidget
import com.sixflags.android.core.ui.components.contentlist.MyPicturesWidget
import com.sixflags.android.core.ui.components.contentlist.RidesCarousel
import com.sixflags.android.core.ui.components.contentlist.ShopsCarousel
import com.sixflags.android.core.ui.components.contentlist.ShowsCarousel
import com.sixflags.android.core.ui.components.loading.LoadingListItem
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsHeader
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_80
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconXSmall
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.ParkStatusPillVerticalPadding
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.PastelOrange
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.SecondaryGreen
import com.sixflags.android.core.ui.theme.SixFlagsShapes
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.home.R
import com.sixflags.android.home.components.ExploreParkWidget
import com.sixflags.android.home.components.FeaturedRestaurantWidget
import com.sixflags.android.home.components.HomeCollapsedToolbar
import com.sixflags.android.home.components.MapPreviewWidget
import com.sixflags.android.home.components.TicketPassesWidget
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.MapEvents.MapViewed
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.OneDayAddonsIntent
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.BuyPassesIntent
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.MyPassedViewed
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.ORIGIN_MY_PASSES
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.ORIGIN_PARK
import com.sixflags.kmp.core.ui.model.RideTypeUiModel.FAMILY
import com.sixflags.kmp.core.ui.model.RideTypeUiModel.THRILL
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.home.presentation.parkhome.ParkHomeViewModel
import com.sixflags.kmp.home.presentation.parkhome.model.MapTypeUiModel.STATIC
import com.sixflags.kmp.home.presentation.parkhome.model.MapUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.InitiateWayFinding
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.RefreshHours
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ReloadContent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.ResetNavigationState
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.SelectGamingReservation
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeAction.SelectRideType
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.AddOnsRowComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.CoasterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.EventsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ExploreParkComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.FooterComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MapComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MobileFoodOrderingComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPassesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.MyPicturesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.PromotionComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RestaurantsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.RidesComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShopsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.ShowsComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.TicketPassComponent
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeState
import kotlinx.coroutines.launch
import org.koin.androidx.compose.get

@OptIn(ExperimentalMaterialApi::class)
@Suppress("LongMethod", "LongParameterList")
@Composable
fun ParkHomeScreen(
    viewModel: ParkHomeViewModel,
    navigateToScanPass: () -> Unit,
    navigateToPasses: () -> Unit,
    navigateToMap: () -> Unit,
    navigateToRides: () -> Unit,
    navigateToDining: () -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToShops: () -> Unit,
    navigateToEvents: () -> Unit,
    navigateToShows: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    navigateToRestaurant: (Int) -> Unit,
    navigateToShopDetail: (Int) -> Unit,
    navigateToShowDetail: (Int) -> Unit,
    navigateToRideDetail: (Int) -> Unit,
    navigateToGamingHouse: () -> Unit,
    analyticsHandler: AnalyticsHandler,
    navigateToBuyPasses: () -> Unit,
    navigateToRestaurantList: () -> Unit,
) {
    val context = LocalContext.current

    setStatusBarColors(isDarkIcons = false)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    val coroutineScope = rememberCoroutineScope()

    val bottomSheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true,
        confirmValueChange = { sheetState ->
            if (sheetState == ModalBottomSheetValue.Hidden) viewModel.onViewAction(ParkHomeAction.DismissSpeedySheet)
            true
        },
    )

    fun toggleSheet(show: Boolean) {
        coroutineScope.launch {
            with(bottomSheetState) {
                if (show) show() else hide()
            }
        }
    }

    LaunchedEffect(key1 = state.displaySpeedySheet, state.shouldNavigateToWayFinding) {
        if (state.shouldNavigateToWayFinding) {
            viewModel.onViewAction(ResetNavigationState)
            navigateToMap()
        }
        toggleSheet(state.displaySpeedySheet)
    }

    var shouldRefresh by rememberSaveable { mutableStateOf(false) }
    ObserveLifecycleEvents(
        onPause = {
            shouldRefresh = true
        },
        onResume = {
            if (shouldRefresh) viewModel.onViewAction(RefreshHours)
        },
    )

    ScreenScroller(listState = listState)
    Screen {
        ModalBottomSheetLayout(
            sheetState = bottomSheetState,
            sheetShape = SixFlagsShapes.large.copy(
                topStart = CornerSize(Dimens.RadiusLarge),
                topEnd = CornerSize(Dimens.RadiusLarge),
            ),
            sheetContent = {
                SpeedyParkingModal(
                    listFolios = state.listFolios,
                    navigateToUploadSpeedyPass = {
                        navigateToScanPass()
                    },
                    navigateToBuyDailySpeedyParking = {
                        navigateToWebView(
                            context,
                            state.speedyDailyStoreUrl.orEmpty(),
                        )
                    },
                    navigateToBuySpeedyParking = { mediaNumber ->
                        viewModel.onViewAction(
                            ParkHomeAction.OpenSpeedyDialog(
                                mediaNumber,
                            ) { navigateToWebView(context, state.speedySeasonStoreUrl.orEmpty()) },
                        )
                    },
                    hasSpeedyLogoAccess = state.hasSpeedyLogoAccess,
                    dialogState = state.dialogState,
                )
            },
        ) {
            ParkHomeScreenContent(
                state = state,
                listState = listState,
                toolbarState = toolbarState,
                openPasses = {
                    analyticsHandler.logEvent(
                        BuyPassesIntent(
                            origin = ORIGIN_PARK,
                            parkId = state.parkId.toString(),
                            parkName = state.parkName,
                        ),
                    )
                    navigateToPasses()
                },
                openPassScan = navigateToScanPass,
                openAddOn = { addon ->
                    analyticsHandler.logEvent(
                        OneDayAddonsIntent(
                            parkId = state.parkId,
                            parkName = state.parkName,
                        ),
                    )
                    navigateToWebView(context, addon.url)
                },
                viewEvent = { uiModel ->
                    viewModel.logEventViewedAnalyticsEvent(uiModel)
                    navigateToWebView(context, uiModel.url.orEmpty())
                },
                openRide = navigateToRideDetail,
                getDirections = { locationName, locationLat, locationLong, rideId ->
                    viewModel.onViewAction(
                        InitiateWayFinding(
                            locationName = locationName,
                            locationLat = locationLat,
                            locationLong = locationLong,
                            rideId = rideId,
                        ),
                    )
                },
                openRestaurant = navigateToRestaurant,
                openShop = navigateToShopDetail,
                openThrillRides = {
                    viewModel.onViewAction(SelectRideType(THRILL))
                    navigateToRides()
                },
                openFamilyRides = {
                    viewModel.onViewAction(SelectRideType(FAMILY))
                    navigateToRides()
                },
                openShow = navigateToShowDetail,
                openRides = navigateToRides,
                openDining = navigateToDining,
                openEvents = navigateToEvents,
                openShows = navigateToShows,
                openMap = {
                    analyticsHandler.logEvent(
                        MapViewed(
                            origin = ORIGIN_PARK,
                            parkId = state.parkId,
                            parkName = state.parkName,
                        ),
                    )
                    navigateToMap()
                },
                reloadContent = { id ->
                    viewModel.onViewAction(ReloadContent(id))
                },
                openShops = navigateToShops,
                openUrl = { url ->
                    navigateToWebView(context, url)
                },
                openGamingHouse = navigateToGamingHouse,
                openGamingReservation = {
                    viewModel.onViewAction(SelectGamingReservation(it))
                    navigateToPasses()
                },
                buyAnotherPass = navigateToBuyPasses,
                navigateToRestaurantList = {
                    viewModel.onViewAction(ParkHomeAction.SelectMobileFoodOrderingFilter)
                    navigateToRestaurantList()
                },
                openSpeedySheet = {
                    viewModel.onViewAction(ParkHomeAction.OpenSpeedySheet)
                },
            )
            HomeCollapsedToolbar(
                state = toolbarState,
                onNavigationClick = toggleNavDrawer,
                showChatCta = true,
                onChatClick = {
                    navigateToWebView(context, state.chatUrl)
                },
                titleContent = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val opeCloseStatus = when {
                            state.isOpen -> stringResource(id = R.string.General_Open)
                            else -> stringResource(id = R.string.ParkCard_ParkClosed)
                        }.uppercase()
                        SixflagsText.Button(
                            text = state.parkName,
                            textColor = White,
                            textAlign = TextAlign.Center,
                            textSize = TextSizeMedium,
                        )
                        if (state.parkHoursText.isNotEmpty()) {
                            VerticalSpacer(SpacingXXXXXSmall)
                            SixflagsText.H6(
                                text = opeCloseStatus,
                                textColor = White,
                                letterSpacing = LetterSpacingTwentyPercent,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress(
    "LongMethod",
    "LongParameterList",
    "ComplexMethod",
    "ktlint:standard:value-parameter-comment",
)
@Composable
private fun ParkHomeScreenContent(
    state: ParkHomeState,
    listState: LazyListState,
    toolbarState: CollapsedToolbarState,
    openPasses: () -> Unit, // Navigate to my passes screen
    openPassScan: () -> Unit, // Navigate to pass scan screen
    openAddOn: (AddOnUiModel) -> Unit,
    openSpeedySheet: () -> Unit,
    viewEvent: (EventUiModel) -> Unit, // Open event detail in web view
    openRide: (Int) -> Unit, // Navigates to Ride
    openRestaurant: (Int) -> Unit, // Navigates to Restaurant menu
    openShop: (Int) -> Unit, // Navigates to Shop detail
    openShow: (Int) -> Unit, // Navigates to Show detail
    openThrillRides: () -> Unit,
    openFamilyRides: () -> Unit,
    openRides: () -> Unit,
    openDining: () -> Unit,
    openEvents: () -> Unit,
    openShows: () -> Unit,
    openMap: () -> Unit,
    openShops: () -> Unit,
    getDirections: (locationName: String, locationLat: Double, locationLong: Double, rideId: Int) -> Unit,
    reloadContent: (contentId: String) -> Unit,
    openUrl: (String) -> Unit,
    openGamingHouse: () -> Unit,
    openGamingReservation: (Long) -> Unit,
    buyAnotherPass: () -> Unit,
    navigateToRestaurantList: () -> Unit,
) {
    val analyticsHandler: AnalyticsHandler = get()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorPrimary),
        state = listState,
        contentPadding = PaddingValues(
            top = toolbarState.height,
        ),
    ) {
        item {
            SixflagsHeader(
                titleText = state.parkName,
                captionText = stringResource(id = R.string.Home_Header_Caption).uppercase(),
                showTicketCta = state.showUploadPassCta,
                onTicketCtaClicked = openPassScan,
                footerContent = {
                    FooterContentForHeader(
                        isOpen = state.isOpen,
                        parkHoursText = state.parkHoursText,
                        parkHoursUrl = state.parkHoursUrl,
                        openParkHours = { openUrl(it) },
                    )
                },
            )
        }

        itemsIndexed(state.contentItems) { index, contentItem ->
            fun refreshBlock() {
                reloadContent(contentItem.id)
            }
            when (contentItem) {
                is MapComponent -> {
                    MapWidget(
                        bannerText = contentItem.bannerText,
                        showMapBanner = contentItem.showMapBanner,
                        map = contentItem.map,
                        onOpenMapClick = openMap,
                    )
                }

                is GamingReservationComponent -> {
                    GamingReservationCarousel(
                        model = contentItem,
                        navigateToPasses = openGamingReservation,
                    )
                }

                is TicketPassComponent -> {
                    TicketPassesWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onClick = buyAnotherPass,
                    )
                }

                is MyPassesComponent -> {
                    MyPassesWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        passCount = contentItem.passCount,
                        onClick = {
                            analyticsHandler.logEvent(
                                MyPassedViewed(
                                    origin = ORIGIN_MY_PASSES,
                                    parkId = state.parkId.toString(),
                                    parkName = state.parkName,
                                    passCount = contentItem.passCount,
                                ),
                            )
                            openPasses()
                        },
                        upgradePass = { openUrl(contentItem.upgradePassUrl) },
                        buyAnotherPass = buyAnotherPass,
                    )
                }

                is MyPicturesComponent -> {
                    MyPicturesWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onClick = { openUrl(contentItem.pomVomUrl) },
                    )
                }

                is PromotionComponent -> {
                    if (contentItem.isPromotionBannerActive) {
                        PromotionBannerWidget(
                            titleText = null,
                            captionText = null,
                            textHeading = contentItem.textHeading,
                            textSubheading1 = contentItem.textSubheading1,
                            textSubheading2 = contentItem.textSubheading2,
                            textButton = contentItem.textButton,
                            textRibbon = contentItem.textRibbon,
                            onClick = { openUrl(contentItem.urlButton) },
                            background = R.drawable.bg_sales_banner,
                        )
                    }
                }

                is MobileFoodOrderingComponent -> {
                    if (state.showMobileFoodOrderingBanner) {
                        MobileFoodOrderingCard(
                            titleText = contentItem.title,
                            captionText = contentItem.caption,
                            discount = MobileFoodOrderingConstants.DISCOUNT,
                            discountType = MobileFoodOrderingConstants.DISCOUNT_TYPE,
                            discountPrefix = MobileFoodOrderingConstants.DISCOUNT_PREFIX,
                            onClick = { navigateToRestaurantList() },
                        )
                    }
                }

                is AddOnsRowComponent -> {
                    AddOnsCarousel(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        addOns = contentItem.addOns.toImmutableList(),
                        titleText = contentItem.title,
                        captionText = contentItem.caption,
                        onAddOnClick = openAddOn,
                        onSpeedyClick = openSpeedySheet,
                        onSeeAllClick = { openUrl(contentItem.storeUrl) },
                    )
                }

                is EventsComponent -> {
                    EventsCarousel(
                        modifier = Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        isAwayFromPark = false,
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        onViewEvent = viewEvent,
                        reloadContent = ::refreshBlock,
                        onSeeAllClick = openEvents,
                        openGamingHouse = openGamingHouse,
                    )
                }

                is RestaurantsComponent -> {
                    RestaurantListWidget(
                        modifier = Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        onRestaurantClick = openRestaurant,
                        reloadContent = ::refreshBlock,
                        onSeeAllClick = openDining,
                    )
                }

                is RidesComponent -> {
                    RidesCarousel(
                        modifier = Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        onViewRide = openRide,
                        onGetDirections = getDirections,
                        reloadContent = ::refreshBlock,
                        onSeeAllClick = openRides,
                    )
                }

                is ShowsComponent -> {
                    ShowsCarousel(
                        modifier = Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        onViewShow = openShow,
                        reloadContent = ::refreshBlock,
                        onSeeAllClick = openShows,
                    )
                }

                is ShopsComponent -> {
                    ShopsCarousel(
                        modifier = Modifier
                            .animateItemPlacement()
                            .animateContentSize(),
                        model = contentItem,
                        onViewShop = openShop,
                        onGetDirections = getDirections,
                        reloadContent = ::refreshBlock,
                        onSeeAllClick = openShops,
                    )
                }

                is ExploreParkComponent -> {
                    ExploreParkWidget(
                        isStartBlock = contentItem.isStartBlock,
                        isEndBlock = contentItem.isEndBlock,
                        titleText = contentItem.title,
                        subtitleText = contentItem.subtitle,
                        openThrillRides = openThrillRides,
                        openFamilyRides = openFamilyRides,
                        openEvents = openEvents,
                        openDining = openDining,
                        openShows = openShows,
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

                else -> {}
            }

            if (contentItem.isEndBlock && index != state.contentItems.lastIndex) {
                VerticalSpacer(size = OneDp)
            }
        }
    }
}

@Composable
private fun FooterContentForHeader(
    isOpen: Boolean,
    parkHoursText: String,
    parkHoursUrl: String?,
    openParkHours: (String) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ParkStatusPillWidget(
            isOpen = isOpen,
        )
        if (isOpen) {
            HorizontalSpacer(SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                text = parkHoursText,
                textColor = White.copy(alpha = ALPHA_80),
                textSize = TextSizeSmall,
            )
        }
        if (parkHoursUrl != null) {
            HorizontalSpacer(weight = ONE)
            ParkHoursPill(
                onClick = { openParkHours(parkHoursUrl) },
            )
        }
    }
}

@Composable
private fun ParkHoursPill(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(modifier) {
        PillButton(onClick = onClick) {
            Icon(
                modifier = Modifier.size(IconXSmall),
                painter = painterResource(id = R.drawable.ic_calendar),
                tint = PrimaryNavyBlue,
                contentDescription = null,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.Pill(
                text = stringResource(id = R.string.Action_Calendar),
                textColor = PrimaryNavyBlue,
            )
        }
    }
}

@Composable
private fun ParkStatusPillWidget(
    isOpen: Boolean,
) {
    val parkStatus = when (isOpen) {
        true -> stringResource(id = R.string.General_Open)
        else -> stringResource(id = R.string.ParkCard_ParkClosed)
    }
    val statusBgColor = when (isOpen) {
        true -> PastelGreen
        else -> PastelOrange
    }
    val indicatorColor = when (isOpen) {
        true -> SecondaryGreen
        else -> PrimaryRed
    }
    val statusTextColor = when (isOpen) {
        true -> TertiaryDarkGreen
        else -> PrimaryRed
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(SpacingXXXSmall))
            .background(statusBgColor)
            .padding(
                vertical = ParkStatusPillVerticalPadding,
                horizontal = SpacingXXXSmall,
            ),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_green_dot),
            contentDescription = null,
            tint = indicatorColor,
        )
        HorizontalSpacer(SpacingXXXSmall)
        SixflagsText.BodySemiBold(
            text = parkStatus,
            textColor = statusTextColor,
            textSize = TextSizeSmall,
        )
    }
}

@Composable
private fun MapWidget(
    bannerText: String,
    showMapBanner: Boolean,
    map: MapUiModel,
    onOpenMapClick: () -> Unit,
) {
    var isMapBannerVisible by remember { mutableStateOf(showMapBanner) }
    MapPreviewWidget(
        bannerText = bannerText,
        shouldShowPopup = isMapBannerVisible,
        mapThumbnailUrl = map.thumbnailUrl,
        displayOverlay = map.type == STATIC,
        onClickOpen = onOpenMapClick,
        onDismissPopup = {
            isMapBannerVisible = false
        },
    )
}

@Composable
private fun RestaurantListWidget(
    modifier: Modifier = Modifier,
    model: RestaurantsComponent,
    onRestaurantClick: (Int) -> Unit,
    reloadContent: () -> Unit,
    onSeeAllClick: () -> Unit,
) {
    ContentWidget(
        modifier = modifier,
        roundedTopCorners = model.isStartBlock,
        roundedBottomCorners = model.isEndBlock,
        titleText = model.title,
        captionText = model.subtitle,
        showSeeAll = model.showSeeAllCta,
        onSeeAllClicked = onSeeAllClick,
    ) {
        if (model.errorMessage != null) {
            ErrorTooltip(
                modifier = Modifier.padding(SpacingLarge),
                text = model.errorMessage.orEmpty(),
                onRetry = reloadContent,
            )
        } else {
            Column(
                modifier = Modifier.padding(
                    top = SpacingLarge,
                    start = SpacingLarge,
                    end = SpacingLarge,
                ),
            ) {
                if (model.inProgress) {
                    repeat(CAROUSEL_LOADING_ITEM_COUNT) {
                        LoadingListItem()
                        ColumnDivider()
                    }
                } else {
                    model.restaurants.forEach { restaurant ->
                        FeaturedRestaurantWidget(
                            restaurant = restaurant,
                            onRestaurantClick = { onRestaurantClick(restaurant.restaurantId) },
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ParkHomeScreen_Preview() {
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    ParkHomeScreenContent(
        state = ParkHomeState.initState(),
        listState = listState,
        toolbarState = toolbarState,
        openPasses = {},
        openPassScan = {},
        openAddOn = {},
        viewEvent = {},
        openRide = {},
        openRestaurant = {},
        openShop = {},
        getDirections = { _, _, _, _ -> },
        openShow = {},
        openThrillRides = {},
        openFamilyRides = {},
        openRides = {},
        openDining = {},
        openEvents = {},
        openShows = {},
        openMap = {},
        openShops = {},
        openUrl = {},
        reloadContent = {},
        openGamingHouse = {},
        openGamingReservation = {},
        buyAnotherPass = {},
        navigateToRestaurantList = {},
        openSpeedySheet = {},
    )
}
