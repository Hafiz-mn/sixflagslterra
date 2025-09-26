package com.sixflags.android.ride.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.AnimatedIconFilterItem
import com.sixflags.android.core.ui.components.AnimatedPullRefreshPill
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SearchRow
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.loading.LoadingListItem
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsCollapsedToolbar
import com.sixflags.android.core.ui.components.toolbar.SixflagsHeader
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.core.UiConstants.LIST_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.core.ui.utils.PullRefreshScreen.RIDE_LIST
import com.sixflags.android.ride.components.RideListItem
import com.sixflags.android.ride.extensions.getAnimRes
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.ride.presentation.ridelist.RideListViewModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.Refresh
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.Retry
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.SearchRides
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.ToggleRideTypeFilter
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.ToggleSearch
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListState
import com.sixflags.kmp.ride.presentation.ridelist.model.RideTypeFilterUiModel
import com.sixflags.kmp.utils.UiTags
import com.sixflags.kmp.utils.UiTags.Navigation.HAMBURGER_MENU

private val contentAnimation = tween<IntOffset>()

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun RideListScreen(
    viewModel: RideListViewModel,
    navigateToRideDetails: (Int) -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToWebView: (Context, String) -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val pullRefreshState =
        rememberPullRefreshState(
            refreshing = state.isRefreshing,
            onRefresh = { viewModel.onViewAction(Refresh) },
        )

    ObserveLifecycleEvents(
        onResume = {
            if (!(state.inProgress || state.isRefreshing)) {
                viewModel.onViewAction(Refresh)
            }
        },
    )

    setStatusBarColors(isDarkIcons = state.isSearching)

    Screen(
        modifier = Modifier.pullRefresh(pullRefreshState, enabled = !state.inProgress),
        backgroundColor = White,
        errorMessage = state.errorMessage,
        onRetry = { viewModel.onViewAction(Retry) },
    ) {
        RidesScreenContent(
            state = state,
            listState = listState,
            navigateToRideDetails = { rideId ->
                viewModel.sendRideSelectedAnalyticsEvent(rideId)
                navigateToRideDetails(rideId)
            },
            navigateToWebView = navigateToWebView,
            toggleNavDrawer = toggleNavDrawer,
            toggleSearch = { viewModel.onViewAction(ToggleSearch()) },
            searchRides = { viewModel.onViewAction(SearchRides(it)) },
            selectRideType = { viewModel.onViewAction(ToggleRideTypeFilter(it)) },
        )

        AnimatedPullRefreshPill(
            listState = listState,
            isRefreshing = state.isRefreshing,
            pullRefreshState = pullRefreshState,
            screen = RIDE_LIST,
        )
    }
}

@Composable
private fun RidesScreenContent(
    state: RideListState,
    listState: LazyListState,
    navigateToRideDetails: (Int) -> Unit,
    navigateToWebView: (Context, String) -> Unit,
    toggleNavDrawer: () -> Unit,
    toggleSearch: () -> Unit,
    searchRides: (String) -> Unit,
    selectRideType: (RideTypeUiModel) -> Unit,
) {
    val context = LocalContext.current
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    val focusManager = LocalFocusManager.current
    val softKeyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    fun clearFocus() {
        focusManager.clearFocus()
        softKeyboard?.hide()
    }

    val contentPadding by animateDpAsState(
        animationSpec = tween(),
        targetValue = if (state.isSearching) Zero else toolbarState.height,
    )
    ScreenScroller(listState = listState)
    LazyColumn(
        modifier = if (state.isSearching) Modifier.displayCutoutPadding() else Modifier,
        state = listState,
        contentPadding = PaddingValues(top = contentPadding),
    ) {
        headerContentItems(
            state = state,
            focusRequester = focusRequester,
            toggleSearch = toggleSearch,
            searchRides = searchRides,
            selectRideType = selectRideType,
            clearFocus = ::clearFocus,
        )
        when {
            state.inProgress -> loadingContentItems()
            else ->
                items(state.rides) { ride ->
                    RideListItem(ride = ride, onClick = { navigateToRideDetails(ride.id) })
                    ColumnDivider(startIndent = SpacingLarge, endIndent = SpacingLarge)
                }
        }
    }

    AnimatedVisibility(
        visible = !state.isSearching,
        exit = slideOutVertically(contentAnimation, targetOffsetY = { -it }),
        enter = slideInVertically(contentAnimation, initialOffsetY = { -it }),
    ) {
        Toolbar(
            state = toolbarState,
            onNavigationClick = toggleNavDrawer,
            onChatClick = {
                navigateToWebView(context, state.chatUrl)
            },
        )
    }
}

private fun getSelectedRideString(selectedRideTypeString: String): String {
    return selectedRideTypeString.lowercase().replaceFirstChar {
        if (it.isLowerCase()) it.titlecase() else it.toString()
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun Toolbar(
    state: CollapsedToolbarState,
    onNavigationClick: () -> Unit,
    onChatClick: () -> Unit,
) {
    SixflagsCollapsedToolbar(
        modifier = Modifier,
        navigationContent = {
            RoundedIconButton(
                modifier = Modifier.tag(HAMBURGER_MENU),
                iconRes = R.drawable.ic_menu,
                onClick = onNavigationClick,
            )
        },
        actionsContent = {
//            RoundedIconButton(
//                modifier = Modifier.tag(MY_TICKETS),
//                iconRes = R.drawable.ic_chat,
//                onClick = onChatClick,
//            )
        },
        titleContent = {
            SixflagsText.Button(
                text = stringResource(id = R.string.Rides_Title),
                textColor = White,
                textAlign = TextAlign.Center,
                textSize = TextSizeMedium,
            )
        },
        isCollapsed = state.isCollapsed,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("LongMethod")
private fun LazyListScope.headerContentItems(
    state: RideListState,
    focusRequester: FocusRequester,
    toggleSearch: () -> Unit,
    searchRides: (String) -> Unit,
    selectRideType: (RideTypeUiModel) -> Unit,
    clearFocus: () -> Unit,
) {
    item {
        Column {
            if (!state.isSearching) {
                SixflagsHeader(
                    modifier = Modifier.tag(UiTags.Common.HEADER_SUBTITLE),
                    titleText = stringResource(id = R.string.Rides_Title),
                    captionText = state.parkName.uppercase(),
                    showTicketCta = false,
                )
                ContentWrapper(roundedTopCorners = true)
            }

            if (!state.inProgress && state.errorMessage.isNullOrBlank()) {
                SearchRow(
                    modifier =
                    Modifier
                        .tag(UiTags.RideList.SEARCH_PARK_FIELD)
                        .animateItemPlacement(contentAnimation)
                        .focusRequester(focusRequester)
                        .onGloballyPositioned {
                            if (state.isSearching) {
                                focusRequester.requestFocus()
                            } else {
                                clearFocus()
                            }
                        }
                        .background(White)
                        .padding(SpacingLarge),
                    toggleSearch = toggleSearch,
                    onTextChange = searchRides,
                    text = state.searchText,
                    isSearchEnabled = state.isSearching,
                    placeholderText = stringResource(R.string.Rides_Search_Placeholder),
                    onImeAction = { clearFocus() },
                )
            }
        }
    }

    if (!state.isSearching && !state.inProgress) {
        item {
            RideTypeFilterRow(
                rideTypes = state.rideTypeFilters.toImmutableList(),
                selectedRideType = state.selectedRideType,
                selectRideType = selectRideType,
            )
        }
    }

    if (!state.inProgress &&
        state.errorMessage.isNullOrBlank() &&
        state.searchCaptionText.isNotEmpty()
    ) {
        item {
            SixflagsText.S4(
                modifier =
                Modifier
                    .background(White)
                    .fillMaxWidth()
                    .padding(horizontal = SpacingXXLarge),
                text = state.searchCaptionText,
                textAlign = TextAlign.Center,
            )
            VerticalSpacer(size = SpacingLarge)
        }
    }
}

private fun LazyListScope.loadingContentItems() {
    items(LIST_LOADING_ITEM_COUNT) {
        LoadingListItem(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingLarge),
        )
    }
}

@Composable
private fun RideTypeFilterRow(
    modifier: Modifier = Modifier,
    rideTypes: ImmutableList<RideTypeFilterUiModel>,
    selectedRideType: RideTypeUiModel?,
    selectRideType: (RideTypeUiModel) -> Unit,
) {
    LazyRow(
        modifier =
        modifier
            .fillMaxWidth()
            .background(color = White),
        contentPadding = PaddingValues(SpacingLarge),
        horizontalArrangement =
        Arrangement.spacedBy(
            SpacingXXLarge,
            Alignment.CenterHorizontally,
        ),
    ) {
        items(rideTypes) { rideType ->
            val alpha by animateFloatAsState(
                targetValue =
                if (selectedRideType != null && !rideType.isSelected) {
                    UiConstants.PERCENT_50
                } else {
                    UiConstants.ONE
                },
            )
            RideTypeFilterItem(
                modifier = Modifier.alpha(alpha),
                item = rideType,
                selectRideType = selectRideType,
            )
        }
    }
}

@Composable
private fun RideTypeFilterItem(
    modifier: Modifier = Modifier,
    item: RideTypeFilterUiModel,
    selectRideType: (RideTypeUiModel) -> Unit,
) {
    AnimatedIconFilterItem(
        modifier =
        modifier.tag(
            if (item.isSelected) {
                UiTags.RideList.RIDE_TYPE_FILTER_SELECTED
            } else {
                UiTags.RideList.RIDE_TYPE_FILTER
            },
        ),
        label = item.label,
        isSelected = item.isSelected,
        animResId = item.type.getAnimRes(),
        onClick = { selectRideType(item.type) },
    )
}
