package com.sixflags.kmp.dining.presentation.restaurants

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.DiningFiltersApplied
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.RestaurantSelected
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTS_COUNT_PLURAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTS_COUNT_SINGULAR
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.util.RestaurantFilterHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.PROCESSING
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.QUEUED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.READY
import com.sixflags.kmp.dining.extension.toRestaurantType
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineFilterUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantListAction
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
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.MOBILE_FOOD_ORDERING
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilterUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class RestaurantListViewModel internal constructor(
    private val restaurantRepository: RestaurantRepository,
    private val uiMapper: RestaurantsUiMapper,
    private val locationHandler: LocationHandler,
    private val errorHandler: ErrorHandler,
    private val parkRepository: ParkRepository,
    private val stringResolver: StringResolver,
    private val foodOrderRepository: FoodOrderRepository,
    private val wayFindingHandler: WayFindingHandler,
    private val analyticsHandler: AnalyticsHandler,
    private val restaurantFilterHandler: RestaurantFilterHandler,
) : SalientViewModel<RestaurantListState, RestaurantListAction>() {
    init {
        loadData(isRefresh = false)
        startOrderStatusPolling()
    }

    private var observeDataJob: Job? = null
    private var orderStatusJob: Job? = null
    private var allRestaurants: List<Restaurant> = emptyList()
    private var userIsInPark: Boolean = false
    private var userIsCloseToLocation: Boolean = false

    override fun initialState(): RestaurantListState = RestaurantListState.initState()

    override fun onViewAction(action: RestaurantListAction) {
        when (action) {
            is FilterByCuisine -> filterRestaurantsByCuisine(cuisineUiModel = action.cuisine)
            is ToggleSearch -> toggleSearchState(
                shouldClearSearchText = action.shouldClearSearchText,
            )

            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.locationLat,
                action.locationLong,
                action.id,
            )

            ResetNavigationState -> resetNavigationState()
            is Retry -> loadData(isRefresh = false)
            Refresh -> loadData(isRefresh = true)
            is ToggleRestaurantOptionFilter -> launchScope {
                filterRestaurantsByOptions(action.filter)
                val currentType = currentState.selectedRestaurantOptionType
                val selectedType = if (currentType == action.filter) null else action.filter
                restaurantFilterHandler.selectRestaurantOptionType(optionType = selectedType?.toRestaurantType())
            } // SearchRestaurant
            else -> {
                (action as SearchRestaurant)
                searchRestaurant(searchQuery = action.searchQuery, toggle = true)
            }
        }
    }

    private fun loadData(isRefresh: Boolean) {
        updateState { state ->
            state.copy(
                inProgress = !isRefresh,
                errorMessage = null,
                isRefreshing = isRefresh,
            )
        }
        // Make sure we cancel collecting the existing flow, if it is already has a consumer
        stopObservingData()
        observeDataJob = launchScope {
            combine(
                flow = parkRepository.observeSelectedPark().filterNotNull(),
                flow2 = restaurantFilterHandler.selectedRestaurantOptionType(),
            ) { park, restaurantType ->
                onParkChange(park, restaurantType)
                foodOrderRepository.observeFoodOrders(park.id).collect { foodOrders ->
                    onFoodOrdersChange(foodOrders)
                }
            }.collect()
        }
    }

    private fun onParkChange(park: Park, restaurantFilterType: RestaurantFilterType?) {
        updateState { state ->
            state.copy(
                parkName = park.name,
                chatUrl = park.chatUrl,
            )
        }
        launchScope {
            restaurantRepository.getSortedRestaurants(park.id).onSuccess { restaurants ->
                onRestaurantsRetrieved(
                    park,
                    restaurants,
                    restaurantFilterType,
                )
            }.onError(::handleError)
        }
    }

    private suspend fun onRestaurantsRetrieved(
        park: Park,
        restaurants: List<Restaurant>,
        restaurantFilterType: RestaurantFilterType?,
    ) {
        allRestaurants = restaurants
        val filterRestaurants = when (restaurantFilterType) {
            MOBILE_FOOD_ORDERING.toRestaurantType() -> restaurants.filter {
                it.hasMobileFoodOrdering && it.acceptsDiningPass
            }

            DINING_PASS.toRestaurantType() -> restaurants.filter { it.hasMobileFoodOrdering && it.acceptsDiningPass }
            else -> restaurants
        }

        this.userIsCloseToLocation = locationHandler.isCloseToLocation(park.location)
        this.userIsInPark = park.hasInteractiveMap() && userIsCloseToLocation
        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                userIsCloseToLocation = userIsCloseToLocation,
                restaurants = uiMapper.mapRestaurants(
                    restaurants = filterRestaurants.getFilteredRestaurants(state.searchText),
                    showWayFindingCTA = userIsInPark,
                ),
                restaurantsCountLabel = getRestaurantCount(filterRestaurants.count()),
                cuisineFilters = uiMapper.mapCuisines(allRestaurants),
                optionFilters = uiMapper.mapRestaurantOptionFilters(
                    allRestaurants,
                    restaurantFilterType,
                ),
            )
        }
        launchScope {
            restaurantFilterHandler.selectRestaurantOptionType(null)
        }
    }

    private fun onFoodOrdersChange(orders: List<FoodOrder>) {
        // We only want to surface food orders to this screen that are of a certain status.
        // These are food orders that are considered 'active/pending' I.E  have not yet been
        // completed or cancelled.
        val activeOrders = orders.filter { it.status in listOf(QUEUED, PROCESSING, READY) }
        // If we have no active orders then we should cancel polling for the order status as
        // its just a waste of resource.
        // Otherwise if we do have active orders and we are not currently polling, then start
        // polling for order status updates
        if (activeOrders.isEmpty()) {
            stopOrderStatusPolling()
        } else if (activeOrders.isNotEmpty() && orderStatusJob == null) {
            startOrderStatusPolling()
        }
        updateState { state ->
            state.copy(
                pendingFoodOrders = uiMapper.mapFoodOrders(activeOrders),
                showOrdersCta = orders.isNotEmpty(),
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

    private fun filterRestaurantsByCuisine(cuisineUiModel: CuisineUiModel) {
        val tappedCuisine = uiMapper.mapCuisineUiModel(cuisineUiModel)
        val updatedFilters = uiMapper.mapSelectedCuisine(currentState.cuisineFilters, tappedCuisine)
        val filteredRestaurants = filterRestaurants(
            cuisineFilters = updatedFilters,
            optionFilters = currentState.optionFilters,
        )

        updateState { state ->
            state.copy(
                userIsCloseToLocation = userIsCloseToLocation,
                cuisineFilters = uiMapper.mapSelectedCuisine(state.cuisineFilters, tappedCuisine),
                restaurantsCountLabel = getRestaurantCount(filteredRestaurants.count()),
                restaurants = uiMapper.mapRestaurants(
                    restaurants = filteredRestaurants,
                    showWayFindingCTA = userIsInPark,
                ),
            )
        }
        logRestaurantFilterEvent()
    }

    private fun filterRestaurantsByOptions(filter: RestaurantOptionFilter) {
        val updatedOptions = currentState.optionFilters.map {
            it.copy(
                isEnabled = if (it.type == filter) !it.isEnabled else it.isEnabled,
            )
        }
        val filteredRestaurants = filterRestaurants(
            cuisineFilters = currentState.cuisineFilters,
            optionFilters = updatedOptions,
        )
        updateState { state ->
            state.copy(
                optionFilters = updatedOptions,
                restaurantsCountLabel = getRestaurantCount(filteredRestaurants.count()),
                restaurants = uiMapper.mapRestaurants(
                    restaurants = filteredRestaurants,
                    showWayFindingCTA = userIsInPark,
                ),
            )
        }
    }

    private fun filterRestaurants(
        cuisineFilters: List<CuisineFilterUiModel>,
        optionFilters: List<RestaurantOptionFilterUiModel>,
    ): List<Restaurant> {
        val selectedCuisine =
            cuisineFilters.firstOrNull { it.isSelected }?.cuisine?.let(uiMapper::mapCuisineUiModel)

        val enabledOptions = optionFilters.filter { it.isEnabled }.map { it.type }

        return allRestaurants.filter {
            if (selectedCuisine != null) {
                selectedCuisine in it.cuisines
            } else {
                true
            }
        }.filter {
            (if (DINING_PASS in enabledOptions) it.acceptsDiningPass else true) && (if (MOBILE_FOOD_ORDERING in enabledOptions) it.hasMobileFoodOrdering else true)
        }
    }

    private fun toggleSearchState(shouldClearSearchText: Boolean) {
        if (shouldClearSearchText) {
            searchRestaurant(searchQuery = "", toggle = !currentState.isSearching)
        } else {
            searchRestaurant(
                searchQuery = currentState.searchText,
                toggle = !currentState.isSearching,
            )
        }
    }

    private fun searchRestaurant(searchQuery: String, toggle: Boolean) {
        val filteredRestaurants = allRestaurants.getFilteredRestaurants(searchQuery)
        val searchCaption = if (searchQuery.isNotEmpty()) {
            stringResolver.resolve(
                id = StringAssetIdentifiers.RESTAURANTS_SEARCH_LABEL,
                arrayOf(filteredRestaurants.count().toString(), searchQuery),
            )
        } else {
            String()
        }
        updateState { state ->
            state.copy(
                searchText = searchQuery,
                userIsCloseToLocation = userIsCloseToLocation,
                restaurants = uiMapper.mapRestaurants(
                    restaurants = filteredRestaurants,
                    showWayFindingCTA = userIsInPark,
                ),
                isSearching = toggle,
                restaurantsCountLabel = getRestaurantCount(filteredRestaurants.count()),
                searchCaptionText = searchCaption,
            )
        }
    }

    private fun List<Restaurant>.getFilteredRestaurants(
        searchQuery: String,
    ): List<Restaurant> {
        return filter { restaurant ->
            restaurant.name.contains(searchQuery.trim(), ignoreCase = true)
        }
    }

    private fun getRestaurantCount(count: Int): String {
        return stringResolver.resolve(
            id = if (count == 1) RESTAURANTS_COUNT_SINGULAR else RESTAURANTS_COUNT_PLURAL,
            args = arrayOf(count.toString()),
        )
    }

    private fun initiateWayFinding(
        locationName: String,
        locationLat: Double,
        locationLong: Double,
        id: Int,
    ) {
        val location = WayFindingLocation(
            name = locationName,
            latitude = locationLat,
            longitude = locationLong,
            id = id.toString(),
        )
        launchScope {
            wayFindingHandler.startWayFinding(to = location)
        }
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = true,
            )
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = false,
            )
        }
    }

    private fun startOrderStatusPolling() {
        stopOrderStatusPolling()
        orderStatusJob = launchScope {
            while (true) {
                delay(REFRESH_ORDER_INTERVAL)
                foodOrderRepository.refreshExistingOrders()
            }
        }
    }

    private fun stopObservingData() {
        if (observeDataJob != null) {
            observeDataJob?.cancel()
            observeDataJob = null
        }
    }

    private fun stopOrderStatusPolling() {
        if (orderStatusJob != null) {
            orderStatusJob?.cancel()
            orderStatusJob = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        launchScope {
            restaurantFilterHandler.selectRestaurantOptionType(null)
        }
        orderStatusJob?.cancel()
    }

    // region analytics
    fun sendRestaurantSelectedAnalyticsEvent(restaurantId: Int) {
        val event = RestaurantSelected(
            restaurant = allRestaurants.first { it.id == restaurantId },
            filters = currentState.cuisineFilters.filter { it.isSelected }.joinToString(","),
            searchQuery = currentState.searchText,
        )
        analyticsHandler.logEvent(event)
    }

    private fun logRestaurantFilterEvent() {
        analyticsHandler.logEvent(
            DiningFiltersApplied(
                filters = currentState.cuisineFilters.joinToString { it.text },
                restaurantCount = currentState.restaurants.count().toString(),
            ),
        )
    }
    // endregion
}

private const val REFRESH_ORDER_INTERVAL = 60_000L // 60 seconds
