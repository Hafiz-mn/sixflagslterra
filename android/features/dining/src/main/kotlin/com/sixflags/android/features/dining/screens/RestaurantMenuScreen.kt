package com.sixflags.android.features.dining.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Surface
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.AnimatedPullRefreshPill
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.ScreenScroller
import com.sixflags.android.core.ui.components.SearchRow
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.RestaurantLocationWidget
import com.sixflags.android.core.ui.components.loading.LoadingListItem
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.CAROUSEL_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.DINING_MENU_TOOLBAR_ANIM_DURATION
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.ObserveLifecycleEvents
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.rememberLocationPermissionState
import com.sixflags.android.core.ui.share.ShareHelper
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.ElevationSmall
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.MenuFilterBackground
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.core.ui.utils.PullRefreshScreen.RESTAURANT_MENU
import com.sixflags.android.dining.R
import com.sixflags.android.features.dining.components.HeroImage
import com.sixflags.android.features.dining.components.MenuItemWidget
import com.sixflags.android.features.dining.components.RestaurantExtras
import com.sixflags.android.features.dining.components.rememberShowToolbarState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.dining.presentation.menu.RestaurantMenuViewModel
import com.sixflags.kmp.dining.presentation.menu.model.CategoryFilterUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.HeaderUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.DismissLocationNotice
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.NavigateBack
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.Refresh
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.Retry
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SearchMenu
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SelectCategory
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.ToggleSearch
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuState
import com.sixflags.kmp.utils.UiTags.Checkout.CANCEL_REMOVE_ITEM
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.FILTER
import com.sixflags.kmp.utils.UiTags.Common.FILTER_SELECTED
import com.sixflags.kmp.utils.UiTags.Common.SEARCH_FIELD
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_DESCRIPTION
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_TITLE
import com.sixflags.kmp.utils.UiTags.MenuItem.HEADER_IMAGE
import com.sixflags.kmp.utils.UiTags.Onboarding.CONTINUE_CTA
import kotlinx.coroutines.launch

@Composable
fun RestaurantMenuScreen(
    viewModel: RestaurantMenuViewModel,
    navigateBack: () -> Unit,
    navigateToMenuItem: (String) -> Unit,
    navigateToBag: () -> Unit,
    isParkHome: Boolean,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            navigateBack()
        }
    }
    BackHandler {
        viewModel.onViewAction(NavigateBack)
    }
    RestaurantMenuScreenContent(
        context = context,
        state = state,
        toggleSearch = { viewModel.onViewAction(ToggleSearch()) },
        searchMenu = { viewModel.onViewAction(SearchMenu(it)) },
        selectCategory = { viewModel.onViewAction(SelectCategory(it.categoryId)) },
        navigateBack = { viewModel.onViewAction(NavigateBack) },
        navigateToMenuItem = { menuItemId ->
            if (state.enableItemDetail) {
                viewModel.sendFoodSelectedAnalyticsEvent(menuItemId)
                navigateToMenuItem(menuItemId)
            }
        },
        navigateToBag = navigateToBag,
        retry = { viewModel.onViewAction(Retry) },
        dismissLocationNotice = { viewModel.onViewAction(DismissLocationNotice) },
        onRefresh = { viewModel.onViewAction(Refresh) },
        isParkHome = isParkHome,
    )
    ConfirmDeleteDialog(state = state.dialogState)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
@Suppress("LongMethod", "LongParameterList")
private fun RestaurantMenuScreenContent(
    context: Context,
    state: RestaurantMenuState,
    toggleSearch: () -> Unit,
    searchMenu: (String) -> Unit,
    selectCategory: (CategoryFilterUiModel) -> Unit,
    navigateBack: () -> Unit,
    navigateToMenuItem: (String) -> Unit,
    navigateToBag: () -> Unit,
    retry: () -> Unit,
    dismissLocationNotice: () -> Unit,
    onRefresh: () -> Unit,
    isParkHome: Boolean,
) {
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val showToolbar by rememberShowToolbarState(listState = listState)
    val toolbarColor by animateColorAsState(
        targetValue = if (showToolbar) White else Transparent,
        animationSpec = tween(durationMillis = DINING_MENU_TOOLBAR_ANIM_DURATION),
    )
    val pullRefreshState =
        rememberPullRefreshState(
            refreshing = state.isRefreshing,
            onRefresh = onRefresh,
        )
    val locationPermState by rememberLocationPermissionState(screenName = SCREEN_NAME)
    val screenBgColor by animateColorAsState(if (state.isSearching) White else ColorPrimary)
    var heroImageHeightPx by remember { mutableStateOf(0) }
    var shareTapped by remember { mutableStateOf(false) }
    setStatusBarColors(color = toolbarColor, isDarkIcons = showToolbar || state.isSearching)

    fun scrollToCategoryHeader(id: String) {
        val itemIndex = state.menuItems.indexOfFirst { it is HeaderUiModel && it.categoryId == id }
        coroutineScope.launch {
            listState.animateScrollToItem(itemIndex + LIST_HEADER_COUNT)
        }
    }

    ObserveLifecycleEvents(
        onResume = {
            shareTapped = false
        },
    )

    ScreenScroller(listState = listState)
    Screen(
        modifier = Modifier.pullRefresh(pullRefreshState),
        backgroundColor = screenBgColor,
        errorMessage = state.errorMessage,
        onRetry = retry,
    ) {
        val isLoading = (state.inProgress || state.isRefreshing) && state.menuItems.isEmpty()
        if (!state.isSearching) {
            HeroImage(
                inProgress = isLoading,
                imageUrl = state.heroImageUrl,
                setOffset = { heroImageHeightPx = it },
                tag = HEADER_IMAGE,
            )
        }
        Column {
            if (!state.isSearching) {
                Box(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = StatusBarHeight)
                        .height(ToolbarHeightCollapsed)
                        .background(toolbarColor),
                ) {
                    RestaurantMenuCollapsedToolbar(
                        title = state.restaurantName,
                        navigateBack = navigateBack,
                        backgroundColor = toolbarColor,
                        isTitleVisible = showToolbar,
                        shareUrl = state.shareUrl,
                        onShareClick = {
                            if (!shareTapped) {
                                context.startActivity(ShareHelper().createShareIntent(state.shareUrl))
                                shareTapped = true
                            }
                        },
                    )
                }
            }
            val listTopPadding =
                if (heroImageHeightPx == 0) {
                    Zero
                } else {
                    heroImageHeightPx.toDp() - StatusBarHeight - ToolbarHeightCollapsed - SpacingNormal
                }
            ScreenListContent(
                state = state,
                listTopOffset = listTopPadding,
                listState = listState,
                toggleSearch = toggleSearch,
                searchMenu = searchMenu,
                selectFilter = { category ->
                    selectCategory(category)
                    scrollToCategoryHeader(category.categoryId)
                },
                navigateToMenuItem = navigateToMenuItem,
                dismissLocationNotice = dismissLocationNotice,
                isParkHome = isParkHome,
                isLocationEnabled = state.isLocationEnabled,
                onLocationBannerClick = {
                    locationPermState.launchRequest()
                },
            )
            // Fill any remaining space if the List does not fill the screen with white background
            Filler()
        }
        ViewBagButton(state = state, onClick = navigateToBag, isParkHome = isParkHome)
        AnimatedPullRefreshPill(
            listState = listState,
            isRefreshing = state.isRefreshing,
            pullRefreshState = pullRefreshState,
            screen = RESTAURANT_MENU,
        )
    }
}

@Composable
private fun BoxScope.ViewBagButton(
    state: RestaurantMenuState,
    onClick: () -> Unit,
    isParkHome: Boolean,
) {
    if (state.displayBagCta) {
        Box(
            modifier =
            Modifier
                .align(BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = SpacingLarge,
                    end = SpacingLarge,
                    bottom = if (!isParkHome) NavigationBarHeight + SpacingNormal else SpacingNormal,
                )
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            SixflagsButton.Primary(
                modifier = Modifier.fillMaxWidth(),
                text = state.bagCtaText,
                onClick = onClick,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("LongMethod")
@Composable
private fun ScreenListContent(
    modifier: Modifier = Modifier,
    listTopOffset: Dp,
    state: RestaurantMenuState,
    listState: LazyListState,
    toggleSearch: () -> Unit,
    searchMenu: (String) -> Unit,
    selectFilter: (CategoryFilterUiModel) -> Unit,
    navigateToMenuItem: (String) -> Unit,
    dismissLocationNotice: () -> Unit,
    onLocationBannerClick: () -> Unit,
    isParkHome: Boolean,
    isLocationEnabled: Boolean,
) {
    val backgroundModifier =
        Modifier
            .fillMaxWidth()
            .background(White)

    val contentPadding by animateDpAsState(
        targetValue = if (state.isSearching) Zero else listTopOffset,
    )

    val focusRequester = remember { FocusRequester() }
    val locationPermissionState by rememberLocationPermissionState(screenName = SCREEN_NAME)

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding =
        PaddingValues(
            top = contentPadding,
        ),
    ) {
        if (!state.locationToastMessage.isNullOrEmpty() && state.showFoodOrderingPill && !state.isSearching) {
            item {
                if (state.sponsor != null) {
                    SponsorCard(
                        modifier =
                        Modifier
                            .clip(
                                RoundedCornerShape(
                                    topStart = RadiusLarge,
                                    topEnd = RadiusLarge,
                                ),
                            )
                            .background(White)
                            .padding(SpacingNormal),
                        sponsor = state.sponsor!!,
                    )
                }
                RestaurantLocationWidget(
                    isRestaurantSponsored = state.sponsor != null,
                    message = state.locationToastMessage!!,
                    onClick = onLocationBannerClick,
                    dismissLocationNotice = dismissLocationNotice,
                    isLocationEnabled = isLocationEnabled,
                    locationPermissionState = locationPermissionState,
                )
            }
        } else {
            item {
                ContentWrapper(roundedTopCorners = !state.isSearching)
                if (state.sponsor != null) {
                    SponsorCard(
                        modifier =
                        Modifier
                            .background(White)
                            .padding(bottom = SpacingNormal),
                        sponsor = state.sponsor!!,
                    )
                }
            }
        }
        if ((state.inProgress || state.isRefreshing) && state.menuItems.isEmpty()) {
            LoadingContent()
        } else {
            if (!state.isSearching) {
                item {
                    RestaurantInfo(
                        modifier = backgroundModifier.padding(horizontal = SpacingLarge),
                        state,
                    )
                }
                stickyHeader {
                    CategoryFilterRow(
                        modifier = backgroundModifier,
                        filters = state.filters.toImmutableList(),
                        onFilterClick = selectFilter,
                    )
                }
            }
            item {
                MenuSearchRow(
                    state = state,
                    toggleSearch = toggleSearch,
                    searchMenu = searchMenu,
                    focusRequester = focusRequester,
                )
            }
            items(state.menuItems) { item ->
                when (item) {
                    is HeaderUiModel -> {
                        SixflagsText.H5(
                            modifier = backgroundModifier.padding(SpacingLarge),
                            text = item.title,
                        )
                    }

                    is MenuItemUiModel -> {
                        MenuItemWidget(
                            menuItem = item,
                            onClick = navigateToMenuItem,
                        )
                    }
                }
            }
        }
        // Empty white box to fill spacing at bottom of list
        item {
            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(White)
                    .padding(
                        bottom = if (!isParkHome) {
                            NavigationBarHeight + SpacingXXLarge
                        } else {
                            SpacingXXXSmall + ButtonHeight
                        },
                    )
                    .windowInsetsPadding(WindowInsets.navigationBars),
            )
        }
    }
}

@Composable
private fun RestaurantInfo(
    modifier: Modifier,
    state: RestaurantMenuState,
) {
    Column(modifier) {
        RestaurantExtras(
            modifier = Modifier.padding(bottom = SpacingXXSmall),
            showDiningPass = state.showDiningPassPill,
            showFoodOrdering = false,
            diningPassLabel = stringResource(id = R.string.RestaurantMenu_AcceptsDiningPass_Label),
        )
        SixflagsText.H4(
            modifier = Modifier.tag(RESTAURANT_TITLE),
            text = state.restaurantName,
        )
        RestaurantExtras(
            modifier = Modifier.padding(bottom = SpacingXXXSmall),
            showDiningPass = false,
            showFoodOrdering = state.showFoodOrderingPill,
            mobileOrderingLabel = stringResource(id = R.string.Home_RestaurantsMobileOrdering_Label),
        )
        if (state.restaurantDescription.isNotEmpty()) {
            SixflagsText.Body(
                modifier = Modifier.tag(RESTAURANT_DESCRIPTION),
                text = state.restaurantDescription,
                textSize = TextSizeSmall,
                textColor = Tertiary,
            )
        }
    }
}

@Composable
private fun CategoryFilterRow(
    modifier: Modifier = Modifier,
    filters: ImmutableList<CategoryFilterUiModel>,
    onFilterClick: (CategoryFilterUiModel) -> Unit,
) {
    Surface(
        modifier = modifier,
        elevation = ElevationSmall,
    ) {
        LazyRow(
            contentPadding = PaddingValues(SpacingLarge),
        ) {
            items(filters) { filter ->
                val bgColor by animateColorAsState(
                    targetValue = if (filter.isSelected) ColorPrimary else MenuFilterBackground,
                )
                val textColor by animateColorAsState(
                    targetValue = if (filter.isSelected) White else ColorPrimary,
                )
                PillButton(
                    modifier = Modifier.tag(if (filter.isSelected) FILTER_SELECTED else FILTER),
                    onClick = { onFilterClick(filter) },
                    backgroundColor = bgColor,
                ) {
                    SixflagsText.Button(
                        text = filter.title,
                        textColor = textColor,
                    )
                }
                HorizontalSpacer(size = SpacingXXXSmall)
            }
        }
    }
}

@Composable
private fun RestaurantMenuCollapsedToolbar(
    title: String,
    navigateBack: () -> Unit,
    backgroundColor: Color,
    isTitleVisible: Boolean,
    shareUrl: String,
    onShareClick: () -> Unit,
) {
    Row(
        modifier =
        Modifier
            .background(backgroundColor)
            .height(ToolbarHeightCollapsed)
            .padding(horizontal = SpacingLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundedIconButton(
            modifier = Modifier.tag(BACK_BUTTON),
            backgroundColor = White,
            iconRes = R.drawable.ic_back,
            iconTint = ColorPrimary,
            onClick = navigateBack,
        )
        HorizontalSpacer(ONE)
        if (isTitleVisible) {
            HorizontalSpacer(size = SpacingLarge)
            SixflagsText.Button(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textColor = ColorPrimary,
            )
        }
        if (shareUrl.isNotEmpty()) {
            RoundedIconButton(
                iconRes = R.drawable.ic_share,
                onClick = onShareClick,
                backgroundColor = White,
                iconTint = ColorPrimary,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LazyItemScope.MenuSearchRow(
    state: RestaurantMenuState,
    toggleSearch: () -> Unit,
    searchMenu: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    val focusManager = LocalFocusManager.current
    val softKeyboard = LocalSoftwareKeyboardController.current

    fun clearFocus() {
        focusManager.clearFocus()
        softKeyboard?.hide()
    }

    Column(
        modifier =
        Modifier
            .background(White)
            .padding(top = if (state.isSearching) SpacingXXLarge else Zero)
            .tag(SEARCH_FIELD),
    ) {
        if (!state.inProgress) {
            SearchRow(
                modifier =
                Modifier
                    .animateItemPlacement(contentAnimation)
                    .focusRequester(focusRequester)
                    .onGloballyPositioned {
                        if (state.isSearching) {
                            focusRequester.requestFocus()
                        } else {
                            clearFocus()
                        }
                    }
                    .padding(SpacingLarge),
                toggleSearch = toggleSearch,
                onTextChange = searchMenu,
                text = state.searchText,
                isSearchEnabled = state.isSearching,
                placeholderText = stringResource(R.string.RestaurantMenu_Search_Placeholder),
                onImeAction = { clearFocus() },
            )
            if (state.searchResultCaption.isNotEmpty()) {
                SixflagsText.S4(
                    modifier =
                    Modifier
                        .background(White)
                        .padding(horizontal = SpacingXXLarge)
                        .animateContentSize()
                        .align(CenterHorizontally),
                    text = state.searchResultCaption,
                    textAlign = TextAlign.Center,
                )
                VerticalSpacer(size = SpacingLarge)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Suppress("FunctionName", "standard:function-naming")
private fun LazyListScope.LoadingContent() {
    items(CAROUSEL_LOADING_ITEM_COUNT) {
        LoadingListItem(
            modifier =
            Modifier
                .animateItemPlacement(contentAnimation)
                .background(color = White)
                .padding(SpacingXXSmall),
        )
    }
}

@Composable
private fun ConfirmDeleteDialog(state: DialogState) {
    when (state) {
        is MessageWithActions -> {
            AlertDialog(
                title = { SixflagsText.H5(text = state.title) },
                message = { SixflagsText.Body(text = state.message) },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .tag(CONTINUE_CTA),
                        text = stringResource(id = R.string.CTA_Continue),
                        onClick = { state.primaryAction() },
                    )
                },
                secondaryAction = {
                    SixflagsButton.Secondary(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .tag(CANCEL_REMOVE_ITEM),
                        text = stringResource(id = R.string.Action_Cancel),
                        onClick = { state.secondaryAction() },
                    )
                },
                onDismissed = { state.secondaryAction() },
            )
        }

        else -> {}
    }
}

private const val LIST_HEADER_COUNT = 5
private const val SCREEN_NAME = "Restaurant Menu Screen"
