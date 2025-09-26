package com.sixflags.kmp.map.presentation.map.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class MapAction : ViewAction {

    /** MUST BE invoked on each URL update on the UI */
    data class UrlUpdated(val url: String) : MapAction()

    /** Invoked when map view detects a url update with a marker ID */
    data class MarkerTapped(val urlWithMarkerId: String) : MapAction()

    /** Invoked when a selected location needs to be dismissed from the map view */
    data object DeselectMarker : MapAction()

    /** Invoked when map needs to be centered to the user's current location */
    data object RecenterMap : MapAction()

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val locationLat: Double,
        val locationLong: Double,
    ) : MapAction()

    /** Invoked to stop way finding and return to default map view */
    data object ExitWayFinding : MapAction()
}
