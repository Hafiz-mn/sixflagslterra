package com.sixflags.kmp.home.presentation.selectpark.map

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ParkEvents.SelectParkMapViewed
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapAction.SelectPark
import com.sixflags.kmp.home.presentation.selectpark.map.model.SelectParkMapState
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach

@ImmutableModel
class SelectParkMapViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val eventBus: EventBus,
    private val uiMapper: SelectParkUiMapper,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<SelectParkMapState, SelectParkMapAction>() {

    init {
        loadData()
    }

    private var currentLocation: Location? = null

    override fun initialState(): SelectParkMapState = SelectParkMapState.initState()

    override fun onViewAction(action: SelectParkMapAction) {
        when (action) {
            is SelectPark -> setSelectedPark(action.selectedPark)
            is ExplorePark -> explorePark(action.selectedPark.parkId)
            /* ClearSelectedPark */
            else -> clearSelectedPark()
        }
    }

    private fun loadData() {
        setLoadingState(isLoading = true)
        launchScope {
            parkRepository.observeParksByLocation().onEach { results ->
                results
                    .onSuccess { parks -> onParksRetrieved(parks) }
                    .onError(::handleError)
            }.collect()
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        updateState { state ->
            state.copy(
                inProgress = isLoading,
            )
        }
    }

    private suspend fun onParksRetrieved(parks: List<Park>) {
        if (locationHandler.hasLocationPermission()) {
            currentLocation = locationHandler.getLastKnownLocation()
            updateState { state ->
                state.copy(
                    // Safe use of Double bang as the above [locationHandler.getLastKnownLocation()]
                    // will never return a null value
                    userLocation = LocationUiModel(
                        currentLocation!!.latitude,
                        currentLocation!!.longitude,
                    ),
                )
            }
        }
        updateState { state ->
            state.copy(
                inProgress = false,
                parks = uiMapper.mapParks(parks, currentLocation),
            )
        }
        analyticsHandler.logEvent(SelectParkMapViewed)
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun setSelectedPark(park: SelectParkUiModel) {
        updateState { state ->
            state.copy(
                selectedPark = park,
            )
        }
    }

    private fun clearSelectedPark() {
        updateState { state ->
            state.copy(selectedPark = null)
        }
    }

    private fun explorePark(parkId: Int) {
        launchScope {
            parkRepository.setSelectedPark(parkId)
            eventBus.sendEvent(RootDestinationChange(destination = ParkHome(parkId)))
        }
    }
}
