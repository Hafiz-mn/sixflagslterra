package com.sixflags.kmp.home.presentation

import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper

abstract class HomeUiMapper(
    private val eventUiMapper: EventUiMapper,
) {

    fun mapEvents(events: List<EventPreview>): List<EventUiModel> {
        return eventUiMapper.mapEventPreviews(events)
    }
}
