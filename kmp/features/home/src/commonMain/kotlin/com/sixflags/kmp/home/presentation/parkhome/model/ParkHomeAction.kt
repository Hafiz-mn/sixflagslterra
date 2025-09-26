package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ParkHomeAction : ViewAction {

    /** Invoked when the content of a particular content item requires a reload of data */
    data class ReloadContent(val contentId: String) : ParkHomeAction()

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val locationLat: Double,
        val locationLong: Double,
        val rideId: Int,
    ) : ParkHomeAction()

    /** Invoked to reset [ParkHomeState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : ParkHomeAction()

    data class SelectRideType(val rideType: RideTypeUiModel) : ParkHomeAction()

    data class SelectGamingReservation(val id: Long) : ParkHomeAction()

    data object RefreshHours : ParkHomeAction()

    data object SelectMobileFoodOrderingFilter : ParkHomeAction()

    data object DismissSpeedySheet : ParkHomeAction()

    data object OpenSpeedySheet : ParkHomeAction()

    data class OpenSpeedyDialog(val mediaNumber: String, val navigateToSeasonUrl: () -> Unit) : ParkHomeAction()
}
