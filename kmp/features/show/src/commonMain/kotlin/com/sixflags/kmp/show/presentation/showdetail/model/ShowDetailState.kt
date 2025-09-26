package com.sixflags.kmp.show.presentation.showdetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true when data is being loaded
 * @param showDetailContent instance of [ShowDetailUiModel] to populate the UI
 * @param shouldNavigateToWayFinding true after the `InitiateWayFinding` is dispatched
 * @param errorMessage text to show in case an error occurs
 * @param shareUrl shareable and shortened firebase dynamic URL deep linking to the show
 */
@ImmutableModel
data class ShowDetailState internal constructor(
    val inProgress: Boolean,
    val errorMessage: String?,
    val shouldNavigateToWayFinding: Boolean,
    val isDirectionsEnabled: Boolean,
    val showDetailContent: ShowDetailUiModel?,
    val shareUrl: String,
) : ViewState {

    companion object {
        fun initState() = ShowDetailState(
            inProgress = false,
            errorMessage = null,
            shouldNavigateToWayFinding = false,
            isDirectionsEnabled = false,
            showDetailContent = null,
            shareUrl = "",
        )
    }
}
