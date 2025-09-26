package com.sixflags.kmp.map.presentation.map.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param mapUrl interactive map URL for park
 * @param mapImageUrl fallback Image URL to be used when an interactive or PDF map is unavailable
 * @param shouldUseImageUrl true when the image URL should be rendered instead of the mapUrl
 * @param isPdfUrl true when [mapUrl] is a URL to a Park's PDF map
 * @param selectionInProgress true when data is being fetched for a tapped location
 * @param selectedMapLocation data for a selected location on the map
 * @param isWayFindingMode true is map is loaded with a way finding URL
 * @param errorMessage text to show in case an error occurs
 * @param displayFiltersPill true if the UI should display a pill for filters
 * @param showWayFindingCTA true if User is within the bounds of the Park whose Map they are viewing
 */
@ImmutableModel
data class MapState internal constructor(
    val mapUrl: String,
    @Deprecated("Should be replaced with [mapUrl]")
    val mapImageUrl: String,
    @Deprecated("Should be replaced with [isPdfUrl]")
    val shouldUseImageUrl: Boolean,
    val isPdfUrl: Boolean,
    val selectionInProgress: Boolean,
    val selectedMapLocation: MapLocationUiModel?,
    val isWayFindingMode: Boolean,
    val errorMessage: String?,
    val filtersPillText: String,
    val displayFiltersPill: Boolean,
    val shouldExitWayFinding: Boolean,
    val showWayFindingCTA: Boolean, // TODO: Move into [MapLocationUiModel]
    val showReCenterCTA: Boolean,
) : ViewState {
    companion object {
        fun initState() = MapState(
            mapUrl = "",
            mapImageUrl = "",
            shouldUseImageUrl = false,
            isPdfUrl = false,
            selectionInProgress = false,
            selectedMapLocation = null,
            isWayFindingMode = false,
            errorMessage = null,
            filtersPillText = "",
            displayFiltersPill = false,
            shouldExitWayFinding = false,
            showWayFindingCTA = false,
            showReCenterCTA = false,
        )
    }
}
