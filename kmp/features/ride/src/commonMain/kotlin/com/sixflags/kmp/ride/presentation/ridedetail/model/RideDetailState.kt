package com.sixflags.kmp.ride.presentation.ridedetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN

/**
 * @param shareUrl shareable and shortened firebase dynamic URL deep linking to the ride
 */
@ImmutableModel
data class RideDetailState internal constructor(
    val inProgress: Boolean,
    val isRefreshing: Boolean,
    val errorMessage: String?,
    val rideStatus: RideStatusUiModel,
    val shouldNavigateToWayFinding: Boolean,
    val showDirectionsCta: Boolean,
    val detailsComponents: List<RideDetailContent>,
    val shareUrl: String,
    val id: Int,
) : ViewState {

    companion object {
        fun initState() = RideDetailState(
            inProgress = false,
            isRefreshing = false,
            errorMessage = null,
            rideStatus = OPEN,
            shouldNavigateToWayFinding = false,
            showDirectionsCta = false,
            detailsComponents = emptyList(),
            shareUrl = "",
            id = 0,
        )
    }
}
