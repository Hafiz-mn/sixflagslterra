package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true when the screen is in a loading state
 * @param isRefreshing true when the screen is in a refreshing state - typically from a pull refresh
 */
@ImmutableModel
data class RestaurantListState internal constructor(
    val inProgress: Boolean,
    val restaurants: List<RestaurantUiModel>,
    val errorMessage: String?,
    val searchText: String,
    val isSearching: Boolean,
    val parkName: String,
    val restaurantsCountLabel: String,
    val cuisineFilters: List<CuisineFilterUiModel>,
    val optionFilters: List<RestaurantOptionFilterUiModel>,
    val searchCaptionText: String,
    val showOrdersCta: Boolean,
    val pendingFoodOrders: List<PendingFoodOrderUiModel>,
    val shouldNavigateToWayFinding: Boolean,
    val isRefreshing: Boolean,
    val userIsCloseToLocation: Boolean,
    val chatUrl: String,
) : ViewState {

    val selectedRestaurantOptionType: RestaurantOptionFilter? = optionFilters
        .firstOrNull { it.isEnabled }
        ?.type

    companion object {
        fun initState() = RestaurantListState(
            inProgress = false,
            restaurants = emptyList(),
            errorMessage = null,
            searchText = "",
            isSearching = false,
            parkName = "",
            restaurantsCountLabel = "",
            cuisineFilters = emptyList(),
            optionFilters = emptyList(),
            searchCaptionText = "",
            showOrdersCta = false,
            pendingFoodOrders = emptyList(),
            shouldNavigateToWayFinding = false,
            isRefreshing = false,
            userIsCloseToLocation = false,
            chatUrl = "",
        )
    }
}
