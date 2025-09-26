package com.sixflags.kmp.event.presentation.eventlist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true when data is being loaded
 * @param titleText title text for the screen
 * @param events list of [EventUiModel]s
 * @param errorMessage text to show in case an error occurs
 */
@ImmutableModel
data class EventListState internal constructor(
    val inProgress: Boolean,
    val titleText: String,
    val events: List<EventUiModel>,
    val errorMessage: String?,
) : ViewState {
    companion object {
        fun initState() = EventListState(
            inProgress = false,
            titleText = "",
            events = emptyList(),
            errorMessage = null,
        )
    }
}
