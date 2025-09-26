package com.sixflags.kmp.show.presentation.showdetail.model

import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ShowDetailAction : ViewAction {
    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val location: LocationUiModel,
        val id: Int,
    ) : ShowDetailAction()

    /** Invoked to reset [ShowDetailState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : ShowDetailAction()

    data object Retry : ShowDetailAction()
}
