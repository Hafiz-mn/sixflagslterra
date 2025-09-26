package com.sixflags.kmp.ride.presentation.ridelist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.ride.presentation.model.RideUiModel

@ImmutableModel
data class RideListState internal constructor(
    val inProgress: Boolean,
    val isRefreshing: Boolean,
    val rides: List<RideUiModel>,
    val errorMessage: String?,
    val searchText: String,
    val isSearching: Boolean,
    val parkName: String,
    val rideTypeFilters: List<RideTypeFilterUiModel>,
    val searchCaptionText: String,
    val chatUrl: String,
) : ViewState {

    val selectedRideType: RideTypeUiModel? = rideTypeFilters
        .firstOrNull { it.isSelected }
        ?.type

    companion object {
        fun initState() = RideListState(
            inProgress = false,
            isRefreshing = false,
            rides = emptyList(),
            errorMessage = null,
            searchText = "",
            isSearching = false,
            parkName = "",
            rideTypeFilters = emptyList(),
            searchCaptionText = "",
            chatUrl = "",
        )
    }
}
