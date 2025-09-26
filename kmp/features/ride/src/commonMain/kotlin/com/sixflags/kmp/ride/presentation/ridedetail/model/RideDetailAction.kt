package com.sixflags.kmp.ride.presentation.ridedetail.model

import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class RideDetailAction : ViewAction {

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val location: LocationUiModel,
        val id: Int,
    ) : RideDetailAction()

    /** Invoked to reset [RideDetailState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : RideDetailAction()

    data object Retry : RideDetailAction()

    data object Refresh : RideDetailAction()
}
