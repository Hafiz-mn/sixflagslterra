@file:Suppress("TooManyFunctions")

package com.sixflags.android.features.dining.screens

import android.content.Context
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.AnimationConstants.DefaultDurationMillis
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.components.AnimatedIconFilterItem
import com.sixflags.android.core.ui.components.AnimatedPullRefreshPill
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SearchRow
import com.sixflags.android.core.ui.components.SwitchWidget
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.loading.LoadingCard
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsCollapsedToolbar
import com.sixflags.android.core.ui.components.toolbar.SixflagsHeader
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.RESTAURANT_BACKGROUND_ANIM_DELAY
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.immutableListOf
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorBorder
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.core.ui.utils.PullRefreshScreen.RESTAURANT_LIST
import com.sixflags.android.dining.R
import com.sixflags.android.features.dining.components.FoodOrderCarousel
import com.sixflags.android.features.dining.components.RestaurantCard
import com.sixflags.android.features.dining.utils.asDrawableRes
import com.sixflags.kmp.dining.presentation.restaurants.RestaurantListViewModel
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineFilterUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.AMERICAN
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.ASIAN
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.BAR
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.CAFE
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.CLASSIC
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.HEALTHY
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.ITALIAN
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.MEXICAN
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.SEAFOOD
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.SNACKS
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel.SWEETS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.FilterByCuisine
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.InitiateWayFinding
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.Refresh
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ResetNavigationState
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.Retry
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.SearchRestaurant
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ToggleRestaurantOptionFilter
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction.ToggleSearch
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListState
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.DINING_PASS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilterUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantUiModel
import com.sixflags.kmp.utils.UiTags.Dining.CUISINE_FILTER
import com.sixflags.kmp.utils.UiTags.Dining.CUISINE_FILTER_SELECTED
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_COUNT
import com.sixflags.kmp.utils.UiTags.Navigation.HAMBURGER_MENU
import com.sixflags.kmp.utils.UiTags.Navigation.PAST_ORDERS

@Composable
fun RestaurantListScreen(
    viewModel: RestaurantListViewModel,
    navigateToRestaurant: (Context, Int, Boolean, Boolean) -> Unit,
    navigateToMap: () -> Unit,
    toggleNavDrawer: () -> Unit,
    navigateToOrders: () -> Unit,
    navigateToOrderDetail: (String) -> Unit,
    openWebView: (Context, String) -> Unit,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    // When we navigate forward and back, we want to refresh the content on the list
    // without displaying a loading state. The [shouldRefresh] gets set when we invoke
    // [navigateToRestaurant]
    var shouldRefresh by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            shouldRefresh = false
            viewModel.onViewAction(Refresh)
        }
    }
    LaunchedEffect(state.shouldNavigateToWayFinding) {
        if (state.shouldNavigateToWayFinding) {
            viewModel.onViewAction(ResetNavigationState)
            navigateToMap()
        }
    }

    RestaurantListScreenContent(
        state = state,
        navigateToRestaurant = { restaurantId, hasMobileFoodOrdering ->
            viewModel.sendRestaurantSelectedAnalyticsEvent(restaurantId)
            shouldRefresh = true
            navigateToRestaurant(
                context,
                restaurantId,
                hasMobileFoodOrdering,
                state.userIsCloseToLocation,
            )
        },
        navigateToMap = { restaurant ->
            viewModel.onViewAction(
                InitiateWayFinding(
                    locationName = restaurant.name,
                    locationLat = restaurant.location.latitude,
                    locationLong = restaurant.location.longitude,
                    id = restaurant.restaurantId,
                ),
            )
        },
        navigateToOrders = navigateToOrders,
        toggleNavDrawer = toggleNavDrawer,
        toggleSearch = { viewModel.onViewAction(ToggleSearch()) },
        searchRestaurant = { viewModel.onViewAction(SearchRestaurant(it)) },
        selectCuisine = { viewModel.onViewAction(FilterByCuisine(it)) },
        navigateToOrderDetail = navigateToOrderDetail,
        retry = { viewModel.onViewAction(Retry) },
        onRefresh = { viewModel.onViewAction(Refresh) },
        optionFilterChange = { viewModel.onViewAction(ToggleRestaurantOptionFilter(it)) },
        openWebView = { url -> openWebView(context, url) },
    )
}

val contentAnimation = spring(
    stiffness = StiffnessMediumLow,
    visibilityThreshold = IntOffset.VisibilityThreshold,
)

@Suppress("LongParameterList")
@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun RestaurantListScreenContent(
    state: RestaurantListState,
    navigateToRestaurant: (Int, Boolean) -> Unit,
    navigateToMap: (RestaurantUiModel) -> Unit,
    toggleNavDrawer: () -> Unit,
    toggleSearch: () -> Unit,
    searchRestaurant: (String) -> Unit,
    selectCuisine: (CuisineUiModel) -> Unit,
    navigateToOrders: () -> Unit,
    navigateToOrderDetail: (String) -> Unit,
    retry: () -> Unit,
    onRefresh: () -> Unit,
    optionFilterChange: (RestaurantOptionFilter) -> Unit,
    openWebView: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    val bgColorAnimDelay = if (state.isSearching) ZERO.toInt() else RESTAURANT_BACKGROUND_ANIM_DELAY
    val bgColorAnimDuration = if (state.isSearching) ZERO.toInt() else DefaultDurationMillis
    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.isRefreshing,
        onRefresh = onRefresh,
    )
    val screenBgColor by animateColorAsState(
        targetValue = if (state.isSearching) White else ColorPrimary,
        animationSpec = tween(delayMillis = bgColorAnimDelay, durationMillis = bgColorAnimDuration),
    )
    setStatusBarColors(isDarkIcons = state.isSearching)
    ScreenScroller(listState = listState)
    Screen(
        modifier = Modifier.pullRefresh(pullRefreshState),
        backgroundColor = screenBgColor,
        errorMessage = state.errorMessage,
        onRetry = retry,
    ) {
        ScreenListContent(
            listState = listState,
            toolbarState = toolbarState,
            state = state,
            onViewMenuClick = navigateToRestaurant,
            onDirectionsClick = navigateToMap,
            toggleSearch = toggleSearch,
            searchRestaurant = searchRestaurant,
            selectCuisine = selectCuisine,
            openOrderDetail = navigateToOrderDetail,
            optionFilterChange = optionFilterChange,
        )

        AnimatedVisibility(
            visible = !state.isSearching,
            exit = slideOutVertically(contentAnimation, targetOffsetY = { -it }),
            enter = slideInVertically(contentAnimation, initialOffsetY = { -it }),
        ) {
            DiningToolbar(
                state = toolbarState,
                onNavigationClick = toggleNavDrawer,
                onChatClick = { openWebView(state.chatUrl) },
                showOrdersCta = state.showOrdersCta,
                onOrdersClick = navigateToOrders,
            )
        }
        AnimatedPullRefreshPill(
            listState = listState,
            isRefreshing = state.isRefreshing,
            pullRefreshState = pullRefreshState,
            screen = RESTAURANT_LIST,
        )
    }
}

@Suppress("LongMethod")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScreenListContent(
    listState: LazyListState,
    toolbarState: CollapsedToolbarState,
    state: RestaurantListState,
    onViewMenuClick: (Int, Boolean) -> Unit,
    onDirectionsClick: (RestaurantUiModel) -> Unit,
    toggleSearch: () -> Unit,
    searchRestaurant: (String) -> Unit,
    selectCuisine: (CuisineUiModel) -> Unit,
    openOrderDetail: (String) -> Unit,
    optionFilterChange: (RestaurantOptionFilter) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val softKeyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    fun clearFocus() {
        focusManager.clearFocus()
        softKeyboard?.hide()
    }

    val contentPadding by animateDpAsState(
        targetValue = if (state.isSearching) SpacingXXXLarge else toolbarState.height,
    )
    Column {
        LazyColumn(
            modifier = if (state.isSearching) Modifier.displayCutoutPadding() else Modifier,
            state = listState,
            contentPadding = PaddingValues(top = contentPadding),
        ) {
            item {
                HeaderContent(
                    state = state,
                    focusRequester = focusRequester,
                    toggleSearch = toggleSearch,
                    searchRestaurant = searchRestaurant,
                    selectCuisine = selectCuisine,
                    clearFocus = ::clearFocus,
                    openOrderDetail = openOrderDetail,
                    optionFilterChange = optionFilterChange,
                )
            }
            if ((state.inProgress || state.isRefreshing) && state.restaurants.isEmpty()) {
                LoadingContent()
            } else if (!state.inProgress && !state.isSearching && state.restaurants.isEmpty()) {
                item { EmptyState() }
            } else {
                if (!state.isSearching) {
                    item { RestaurantCountText(label = state.restaurantsCountLabel) }
                }
                items(state.restaurants) { restaurant ->
                    RestaurantCard(
                        modifier = Modifier
                            .animateItemPlacement(contentAnimation)
                            .background(color = White),
                        restaurant = restaurant,
                        onViewMenuClick = {
                            onViewMenuClick(
                                restaurant.restaurantId,
                                restaurant.hasMobileFoodOrdering,
                            )
                        },
                        onDirectionsClick = { onDirectionsClick(restaurant) },
                    )
                }
            }
        }
        Filler()
    }
}

@Suppress("LongMethod")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LazyItemScope.HeaderContent(
    state: RestaurantListState,
    focusRequester: FocusRequester,
    toggleSearch: () -> Unit,
    searchRestaurant: (String) -> Unit,
    selectCuisine: (CuisineUiModel) -> Unit,
    clearFocus: () -> Unit,
    openOrderDetail: (String) -> Unit,
    optionFilterChange: (RestaurantOptionFilter) -> Unit,
) {
    Column(
        modifier = Modifier
            .animateItemPlacement(contentAnimation)
            .animateContentSize(),
    ) {
        if (!state.isSearching) {
            SixflagsHeader(
                titleText = stringResource(id = R.string.BottomNavigation_Dining_Label),
                captionText = state.parkName.uppercase(),
                showTicketCta = false,
            )
            if (state.pendingFoodOrders.isNotEmpty()) {
                FoodOrderCarousel(
                    orders = state.pendingFoodOrders.toImmutableList(),
                    onOrderClick = openOrderDetail,
                )
            } else {
                ContentWrapper(roundedTopCorners = true)
            }
        }
        if (!state.inProgress && state.errorMessage.isNullOrBlank()) {
            SearchRow(
                modifier = Modifier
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
                onTextChange = searchRestaurant,
                text = state.searchText,
                isSearchEnabled = state.isSearching,
                placeholderText = stringResource(R.string.Restaurants_Search_Placeholder),
                onImeAction = { clearFocus() },
            )
            if (state.searchCaptionText.isNotEmpty()) {
                SixflagsText.S4(
                    modifier = Modifier
                        .background(White)
                        .fillMaxWidth()
                        .padding(horizontal = SpacingXXLarge),
                    text = state.searchCaptionText,
                    textAlign = TextAlign.Center,
                )
                VerticalSpacer(size = SpacingLarge)
            }
        }
        if (!state.isSearching && !state.inProgress) {
            CuisinesFilterRow(
                modifier = Modifier.animateItemPlacement(contentAnimation),
                cuisines = state.cuisineFilters.toImmutableList(),
                selectCuisine = selectCuisine,
            )
            state.optionFilters.forEach { uiModel ->
                RestaurantOptionFilterRow(
                    uiModel = uiModel,
                    optionFilterChange = { optionFilterChange(uiModel.type) },
                )
                Box(
                    modifier = Modifier
                        .background(White)
                        .fillMaxWidth()
                        .padding(horizontal = SpacingLarge)
                        .height(OneDp)
                        .background(ColorBorder),
                )
            }
        }
    }
}

@Composable
private fun RestaurantOptionFilterRow(
    modifier: Modifier = Modifier,
    uiModel: RestaurantOptionFilterUiModel,
    optionFilterChange: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = SpacingLarge, vertical = SpacingNormal),
        verticalAlignment = CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(IconDefault),
            painter = painterResource(id = uiModel.type.asDrawableRes()),
            contentDescription = null,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        SixflagsText.Body(
            modifier = Modifier.weight(ONE),
            text = uiModel.labelText,
        )
        SwitchWidget(
            checked = uiModel.isEnabled,
            onCheckChange = { optionFilterChange() },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("FunctionName")
private fun LazyListScope.LoadingContent() {
    items(CAROUSEL_LOADING_ITEM_COUNT) {
        LoadingCard(
            modifier = Modifier
                .animateItemPlacement(contentAnimation)
                .background(color = White)
                .padding(SpacingLarge),
        )
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun DiningToolbar(
    state: CollapsedToolbarState,
    onNavigationClick: () -> Unit,
    onChatClick: () -> Unit,
    onOrdersClick: () -> Unit,
    showOrdersCta: Boolean,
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
            if (showOrdersCta) {
                RoundedIconButton(
                    modifier = Modifier.tag(PAST_ORDERS),
                    iconRes = R.drawable.ic_order,
                    onClick = onOrdersClick,
                )
            }
//            RoundedIconButton(
//                iconRes = R.drawable.ic_chat,
//                onClick = onChatClick,
//            )
        },
        titleContent = {
            SixflagsText.Button(
                text = stringResource(id = R.string.BottomNavigation_Dining_Label),
                textColor = White,
                textAlign = TextAlign.Center,
                textSize = Dimens.TextSizeMedium,
            )
        },
        isCollapsed = state.isCollapsed,
    )
}

@Composable
private fun RestaurantCountText(
    modifier: Modifier = Modifier,
    label: String,
) {
    SixflagsText.H5(
        text = label,
        modifier = modifier
            .fillMaxWidth()
            .background(color = White)
            .tag(RESTAURANT_COUNT)
            .padding(
                top = SpacingLarge,
                start = SpacingLarge,
                bottom = SpacingLarge,
            ),
    )
}

@Composable
private fun CuisinesFilterRow(
    modifier: Modifier = Modifier,
    cuisines: ImmutableList<CuisineFilterUiModel>,
    selectCuisine: (CuisineUiModel) -> Unit,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(color = White),
        contentPadding = PaddingValues(SpacingLarge),
        horizontalArrangement = Arrangement.spacedBy(SpacingXXLarge),
    ) {
        items(cuisines) { cuisine ->
            val alpha by animateFloatAsState(
                targetValue = if (cuisines.any { it.isSelected } && !cuisine.isSelected) PERCENT_50 else ONE,
            )
            CuisineItem(
                modifier = Modifier.alpha(alpha),
                item = cuisine,
                selectCuisine = selectCuisine,
            )
        }
    }
}

@Composable
private fun CuisineItem(
    modifier: Modifier = Modifier,
    item: CuisineFilterUiModel,
    selectCuisine: (CuisineUiModel) -> Unit,
) {
    AnimatedIconFilterItem(
        modifier = modifier.tag(if (item.isSelected) CUISINE_FILTER_SELECTED else CUISINE_FILTER),
        label = item.text,
        isSelected = item.isSelected,
        animResId = item.getCuisineAnimatedIcon(),
        onClick = { selectCuisine(item.cuisine) },
    )
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White)
            .padding(top = SpacingXXXLarge),
        verticalArrangement = Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_alert),
            contentDescription = null,
            tint = Tertiary,
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.H5(
            text = stringResource(id = R.string.General_Error),
            textAlign = TextAlign.Center,
        )
        VerticalSpacer(size = SpacingXXXXXSmall)
        SixflagsText.Body(
            text = stringResource(id = R.string.Restaurants_EmptyState_Caption),
            textAlign = TextAlign.Center,
            textColor = Tertiary,
        )
    }
}

@RawRes
private fun CuisineFilterUiModel.getCuisineAnimatedIcon(): Int {
    return when (this.cuisine) {
        AMERICAN -> R.raw.lottie_cuisine_american
        MEXICAN -> R.raw.lottie_cuisine_mexican
        ITALIAN -> R.raw.lottie_cuisine_italian
        HEALTHY -> R.raw.lottie_cuisine_healthy
        SNACKS -> R.raw.lottie_cuisine_snacks
        BAR -> R.raw.lottie_cuisine_bar
        ASIAN -> R.raw.lottie_cuisine_asian
        CLASSIC -> R.raw.lottie_cuisine_classic
        SEAFOOD -> R.raw.lottie_cuisine_seafood
        CAFE -> R.raw.lottie_cuisine_cafe
        SWEETS -> R.raw.lottie_cuisine_sweets
        else -> R.raw.lottie_cuisine_unknown
    }
}

@Preview
@Composable
private fun DiningToolbar_Preview() {
    DiningToolbar(
        state = CollapsedToolbarState(isCollapsed = true, 200.dp),
        onNavigationClick = {},
        onChatClick = {},
        showOrdersCta = true,
        onOrdersClick = {},
    )
}

@Preview
@Composable
private fun HeaderContent_Preview() {
    val state = RestaurantListState.initState()
    LazyColumn {
        item {
            HeaderContent(
                state = state,
                focusRequester = FocusRequester(),
                toggleSearch = {},
                searchRestaurant = {},
                selectCuisine = {},
                clearFocus = {},
                openOrderDetail = {},
                optionFilterChange = {},
            )
        }
    }
}

@Preview
@Composable
private fun CuisineFilterItem_Preview() {
    val filterUiModel = CuisineFilterUiModel(
        cuisine = AMERICAN,
        text = "American",
        isSelected = true,
    )
    val filterUiModel2 = CuisineFilterUiModel(
        cuisine = MEXICAN,
        text = "Mexican",
        isSelected = false,
    )
    CuisinesFilterRow(cuisines = immutableListOf(filterUiModel, filterUiModel2)) {}
}

@Preview
@Composable
private fun RestaurantOptionFilterRow_Preview() {
    RestaurantOptionFilterRow(
        uiModel = RestaurantOptionFilterUiModel(
            type = DINING_PASS,
            labelText = "Dining Pass",
            isEnabled = true,
        ),
        optionFilterChange = {},
    )
}
