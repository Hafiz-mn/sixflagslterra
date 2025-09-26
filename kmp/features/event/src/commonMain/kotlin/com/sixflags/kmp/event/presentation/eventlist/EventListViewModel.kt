package com.sixflags.kmp.event.presentation.eventlist

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.event.EventRepository
import com.sixflags.kmp.core.domain.event.model.EventPreview
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.EventAnalyticsEvents.EventViewIntent
import com.sixflags.kmp.core.ui.analytics.events.EventAnalyticsEvents.EventsListViewed
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.event.EventUiMapper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.event.presentation.eventlist.model.EventListAction
import com.sixflags.kmp.event.presentation.eventlist.model.EventListState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class EventListViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val eventRepository: EventRepository,
    private val uiMapper: EventUiMapper,
    private val errorHandler: ErrorHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<EventListState, EventListAction>() {

    private var park: Park? = null

    override fun initialState() = EventListState.initState()

    override fun onViewAction(action: EventListAction) {
        when (action) {
            else -> loadData()
        }
    }

    init {
        loadData()
    }

    private fun loadData() {
        updateState { state ->
            state.copy(
                inProgress = true,
                errorMessage = null,
            )
        }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull()
                .collect { park ->
                    this@EventListViewModel.park = park
                    eventRepository.getEvents(parkId = park.id)
                        .onSuccess { events -> onEventsRetrieved(park, events) }
                        .onError(::handleError)
                }
        }
    }

    private fun onEventsRetrieved(park: Park, events: List<EventPreview>) {
        val titleText = uiMapper.createEventListTitle(park)
        val uiModels = uiMapper.mapEventPreviews(events)
        updateState { state ->
            state.copy(
                inProgress = false,
                titleText = titleText,
                events = uiModels,
            )
        }
        logEventListViewedAnalyticsEvent(
            id = park.id,
            name = park.name,
        )
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun logEventListViewedAnalyticsEvent(id: Int, name: String) {
        analyticsHandler.logEvent(
            EventsListViewed(
                parkId = id,
                parkName = name,
            ),
        )
    }

    fun logEventViewAnalyticsEvent(uiModel: EventUiModel) {
        val event = EventViewIntent(
            parkId = park!!.id,
            parkName = park!!.name,
            eventId = uiModel.id,
            eventName = uiModel.name,
        )
        analyticsHandler.logEvent(event)
    }
}
