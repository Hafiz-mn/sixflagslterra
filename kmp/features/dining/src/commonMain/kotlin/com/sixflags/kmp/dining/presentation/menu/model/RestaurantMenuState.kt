package com.sixflags.kmp.dining.presentation.menu.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true if the screen is in a loading state
 * @param isRefreshing true if the screen is in a refreshing state - typically from a pull refresh
 * @param searchText The text used to populate the search input field
 * @param searchResultCaption The caption text displayed with the count of search results
 * @param isSearching true if the ui state is in the collapsed search state
 * @param shareUrl shareable and shortened firebase dynamic URL deep linking to the restaurant's menu
 * @param enableItemDetail true if the navigation to item detail should be enabled.
 */
@ImmutableModel
data class RestaurantMenuState(
    val inProgress: Boolean,
    val errorMessage: String?,
    val heroImageUrl: String,
    val showDiningPassPill: Boolean,
    val restaurantName: String,
    val showFoodOrderingPill: Boolean,
    val restaurantDescription: String,
    val filters: List<CategoryFilterUiModel>,
    val searchText: String,
    val isSearching: Boolean,
    val menuItems: List<MenuUiModel>,
    val searchResultCaption: String,
    val displayBagCta: Boolean,
    val bagCtaText: String,
    val dialogState: DialogState,
    val shouldNavigateBack: Boolean,
    val shareUrl: String,
    val locationToastMessage: String?,
    val isRefreshing: Boolean,
    val enableItemDetail: Boolean,
    val sponsor: SponsorUiModel? = null,
    val isLocationEnabled: Boolean,
) : ViewState {
    companion object {
        fun initState() = RestaurantMenuState(
            inProgress = false,
            errorMessage = null,
            heroImageUrl = "",
            showDiningPassPill = false,
            showFoodOrderingPill = false,
            restaurantDescription = "",
            restaurantName = "",
            filters = emptyList(),
            searchText = "",
            isSearching = false,
            menuItems = emptyList(),
            searchResultCaption = "",
            displayBagCta = false,
            bagCtaText = "",
            dialogState = DialogState.None,
            shouldNavigateBack = false,
            shareUrl = "",
            locationToastMessage = null,
            isRefreshing = false,
            enableItemDetail = false,
            sponsor = null,
            isLocationEnabled = false,
        )
    }
}
