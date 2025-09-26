package com.sixflags.kmp.ride.presentation.ridelist.model

import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class RideListAction : ViewAction {

    data class ToggleSearch(val shouldClearSearchText: Boolean = true) : RideListAction()

    data class SearchRides(val searchQuery: String) : RideListAction()

    data class ToggleRideTypeFilter(val type: RideTypeUiModel) : RideListAction()

    data object Retry : RideListAction()

    data object Refresh : RideListAction()
}
