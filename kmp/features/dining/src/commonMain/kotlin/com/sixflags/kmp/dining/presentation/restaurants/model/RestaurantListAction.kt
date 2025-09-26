package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class RestaurantListAction : ViewAction {

    data class ToggleSearch(val shouldClearSearchText: Boolean = true) : RestaurantListAction()

    data class SearchRestaurant(val searchQuery: String) : RestaurantListAction()

    data class FilterByCuisine(val cuisine: CuisineUiModel) : RestaurantListAction()

    data class ToggleRestaurantOptionFilter(
        val filter: RestaurantOptionFilter,
    ) : RestaurantListAction()

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val locationLat: Double,
        val locationLong: Double,
        val id: Int,
    ) : RestaurantListAction()

    /** Invoked to reset [RestaurantListState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : RestaurantListAction()

    data object Retry : RestaurantListAction()

    data object Refresh : RestaurantListAction()
}
