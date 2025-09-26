package com.sixflags.kmp.dining.presentation.menu

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenu
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.FoodSelected
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_ACTION_VIEWBAG
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_ALERT_CLEARBAGMESSAGE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_ALERT_CLEARBAGTITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_LOCATIONTOAST_BEINPARK
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_LOCATIONTOAST_SHARELOCATION
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.deeplinks.DeepLinkProvider.Companion.createDeepLinkToRestaurant
import com.sixflags.kmp.core.ui.deeplinks.DynamicLinkGenerator
import com.sixflags.kmp.core.ui.deeplinks.model.SocialMetaData
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.DismissLocationNotice
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.NavigateBack
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.Retry
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SearchMenu
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.SelectCategory
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuAction.ToggleSearch
import com.sixflags.kmp.dining.presentation.menu.model.RestaurantMenuState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterNotNull
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@ImmutableModel
class RestaurantMenuViewModel internal constructor(
    private val args: Args,
    private val restaurantRepository: RestaurantRepository,
    private val parkRepository: ParkRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: RestaurantMenuUiMapper,
    private val restaurantMenuHandler: RestaurantMenuHandler,
    private val bagRepository: BagRepository,
    private val stringResolver: StringResolver,
    private val dynamicLinkGenerator: DynamicLinkGenerator,
    private val locationHandler: LocationHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<RestaurantMenuState, RestaurantMenuAction>() {

    data class Args(
        val restaurantId: Int,
    )

    private var observeDataJob: Job? = null
    private val unfilteredMenuItems = mutableListOf<MenuUiModel>()

    init {
        clearBag()
        loadMenu(
            restaurantId = args.restaurantId,
            isRefresh = false,
        )
        observeBag()
    }

    override fun initialState(): RestaurantMenuState = RestaurantMenuState.initState()

    override fun onViewAction(action: RestaurantMenuAction) {
        when (action) {
            is ToggleSearch -> onToggleSearch(action.shouldClearSearchText)
            is SelectCategory -> onToggleCategory(action.id)
            is SearchMenu -> searchMenu(action.searchQuery, toggle = true)
            NavigateBack -> onNavigateBack()
            DismissLocationNotice -> dismissLocationNotice()
            Retry -> loadMenu(args.restaurantId, isRefresh = false)
            /* Refresh */
            else -> loadMenu(args.restaurantId, isRefresh = true)
        }
    }

    private fun clearBag() {
        launchScope {
            bagRepository.clearBag()
        }
    }

    private fun loadMenu(restaurantId: Int, isRefresh: Boolean) {
        updateState { state ->
            state.copy(
                inProgress = !isRefresh,
                errorMessage = null,
                isRefreshing = isRefresh,
            )
        }
        // We need to ensure we cancel collecting the flow if it already has a consumer
        stopObservingData()
        observeDataJob = launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                val userIsInPark = locationHandler.isCloseToLocation(park.location)
                val locationIsEnabled = locationHandler.hasLocationPermission()
                val locationText = when {
                    !locationIsEnabled ->
                        stringResolver.resolve(RESTAURANTMENU_LOCATIONTOAST_SHARELOCATION)

                    !userIsInPark ->
                        stringResolver.resolve(RESTAURANTMENU_LOCATIONTOAST_BEINPARK)

                    else -> null
                }
                restaurantRepository.getRestaurantById(restaurantId)
                    .onSuccess { restaurantMenuHandler.postSelectedRestaurant(it) }
                restaurantRepository.getRestaurantMenu(
                    parkId = park.id,
                    restaurantId = restaurantId,
                ).onSuccess { menu ->
                    onMenuRetrieved(
                        parkId = park.id,
                        restaurantMenu = menu,
                        locationText = locationText,
                        isLocationEnabled = locationIsEnabled,
                    )
                }.onError(::handleError)
            }
        }
    }

    private suspend fun onMenuRetrieved(
        parkId: Int,
        restaurantMenu: RestaurantMenu,
        locationText: String?,
        isLocationEnabled: Boolean,
    ) {
        val allMenuItems = restaurantMenu.categories.flatMap { category -> category.menuItems }
        // Post the menu items to the menu handler, so we have this data available throughout
        // the various screens of this menu ordering flow.
        restaurantMenuHandler.postMenuItems(allMenuItems.filterIsInstance<RichMenuItem>())
        val uiModels = uiMapper.mapMenu(restaurantMenu.categories)
        with(unfilteredMenuItems) {
            clear()
            addAll(uiModels)
        }
        val shareLink = createShareLink(parkId = parkId, restaurant = restaurantMenu.restaurant)

        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                errorMessage = null,
                heroImageUrl = restaurantMenu.restaurant.imageUrl,
                showDiningPassPill = restaurantMenu.restaurant.acceptsDiningPass,
                restaurantName = restaurantMenu.restaurant.name,
                showFoodOrderingPill = restaurantMenu.restaurant.hasMobileFoodOrdering,
                restaurantDescription = restaurantMenu.restaurant.description.orEmpty(),
                filters = uiMapper.mapCategories(restaurantMenu.categories),
                menuItems = uiModels,
                shareUrl = shareLink.orEmpty(),
                locationToastMessage = locationText,
                // If we have locationText then the user is either not at park or no location enabled.
                enableItemDetail = restaurantMenu.restaurant.hasMobileFoodOrdering && locationText == null,
                sponsor = restaurantMenu.restaurant.sponsor?.toUiModel(stringResolver = stringResolver),
                isLocationEnabled = isLocationEnabled,
            )
        }
    }

    private suspend fun createShareLink(parkId: Int, restaurant: Restaurant): String? {
        val deepLink = createDeepLinkToRestaurant(parkId, restaurant.id)
        val linkInfo = SocialMetaData(
            title = restaurant.name,
            description = restaurant.description.orEmpty(),
            thumbnailUrl = restaurant.imageUrl,
        )
        return suspendCoroutine { continuation ->
            dynamicLinkGenerator.generateShortLink(
                deepLink = deepLink,
                linkMetaData = linkInfo,
                onGenerateSuccess = {
                    continuation.resume(it)
                },
                onGenerateFailure = {
                    continuation.resume(null)
                },
            )
        }
    }

    private fun observeBag() {
        launchScope {
            bagRepository.observeBag().collect { bag ->
                onBagChange(bag)
            }
        }
    }

    private fun onBagChange(bag: Bag) {
        val bagTotal = bag.items
            .sumOf { it.subTotal }
            .let { CurrencyFormatter.format(it) }
        updateState { state ->
            state.copy(
                displayBagCta = bag.items.isNotEmpty(),
                bagCtaText = stringResolver.resolve(
                    RESTAURANTMENU_ACTION_VIEWBAG,
                    arrayOf(bagTotal),
                ),
            )
        }
    }

    private fun onToggleSearch(shouldClearText: Boolean) {
        if (shouldClearText) {
            searchMenu(searchQuery = "", toggle = !currentState.isSearching)
        } else {
            searchMenu(
                searchQuery = currentState.searchText,
                toggle = !currentState.isSearching,
            )
        }
    }

    private fun searchMenu(searchQuery: String, toggle: Boolean) {
        val filteredItems = unfilteredMenuItems
            .filterIsInstance<MenuItemUiModel>()
            .filter { menuItem -> menuItem.title.contains(searchQuery.trim(), ignoreCase = true) }
        val searchCaptionText =
            if (searchQuery.isNotEmpty()) {
                uiMapper.mapSearchResultText(filteredItems.count(), searchQuery)
            } else {
                ""
            }
        updateState { state ->
            state.copy(
                searchText = searchQuery,
                isSearching = toggle,
                menuItems = if (toggle) filteredItems else unfilteredMenuItems,
                searchResultCaption = if (toggle) searchCaptionText else "",
            )
        }
    }

    private fun onToggleCategory(id: String) {
        val currentCategories = currentState.filters.toMutableList()
        val selectedIndex = currentCategories.indexOfFirst { it.categoryId == id }
        val updatedCategories = currentCategories.mapIndexed { index, categoryFilterUiModel ->
            // If this is the toggled category, then invert its current selected state
            // otherwise any other category should be set to false.
            categoryFilterUiModel.copy(
                isSelected = !categoryFilterUiModel.isSelected && index == selectedIndex,
            )
        }
        updateState { state ->
            state.copy(
                filters = updatedCategories,
            )
        }
    }

    private fun onNavigateBack() {
        if (currentState.displayBagCta) {
            updateState { state ->
                state.copy(
                    dialogState = MessageWithActions(
                        title = stringResolver.resolve(RESTAURANTMENU_ALERT_CLEARBAGTITLE),
                        message = stringResolver.resolve(RESTAURANTMENU_ALERT_CLEARBAGMESSAGE),
                        primaryAction = ::onConfirmNavigateBack,
                        secondaryAction = ::onCancelNavigateBack,
                    ),
                )
            }
        } else {
            onConfirmNavigateBack()
        }
    }

    private fun onConfirmNavigateBack() {
        clearBag()
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
                shouldNavigateBack = true,
            )
        }
    }

    private fun onCancelNavigateBack() {
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun dismissLocationNotice() {
        updateState { state ->
            state.copy(
                locationToastMessage = null,
            )
        }
    }

    private fun stopObservingData() {
        if (observeDataJob != null) {
            observeDataJob?.cancel()
            observeDataJob = null
        }
    }

    // region analytics
    fun sendFoodSelectedAnalyticsEvent(menuItemId: String) {
        val event = FoodSelected(
            menuItem = restaurantMenuHandler.menuItems.value.first { it.id == menuItemId },
            restaurant = restaurantMenuHandler.selectedRestaurant.value!!,
            searchQuery = currentState.searchText,
        )
        analyticsHandler.logEvent(event)
    }
    // endregion
}
