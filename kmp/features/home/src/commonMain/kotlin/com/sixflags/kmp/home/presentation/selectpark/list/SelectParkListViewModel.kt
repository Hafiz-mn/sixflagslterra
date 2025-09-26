package com.sixflags.kmp.home.presentation.selectpark.list

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.Location
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.home.presentation.selectpark.SelectParkUiMapper
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ExplorePark
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.ToggleSearch
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListAction.UpdateSearchTextFilterParks
import com.sixflags.kmp.home.presentation.selectpark.list.model.SelectParkListState
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach

@ImmutableModel
class SelectParkListViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val uiMapper: SelectParkUiMapper,
    private val eventBus: EventBus,
) : SalientViewModel<SelectParkListState, SelectParkListAction>() {

    init {
        loadData()
    }

    private var unfilteredParks: List<Park> = emptyList()
    private var currentLocation: Location? = null

    override fun initialState(): SelectParkListState = SelectParkListState.initState()

    override fun onViewAction(action: SelectParkListAction) {
        when (action) {
            is UpdateSearchTextFilterParks -> {
                filterParks(
                    searchQuery = action.searchQuery,
                    toggle = true,
                )
            }

            is ToggleSearch -> {
                toggleSearchState(shouldClearSearchText = action.shouldClearSearchText)
            }
            /* Explore Park */
            else -> {
                val parkId = (action as ExplorePark).parkId
                navigateToPark(parkId)
            }
        }
    }

    private fun loadData() {
        setLoadingState(isLoading = true)
        launchScope {
            parkRepository.observeParksByLocation()
                .onEach { results ->
                    results
                        .onSuccess { parks -> onParksRetrieved(parks) }
                        .onError(::handleError)
                }.collect()
        }
    }

    private suspend fun onParksRetrieved(parks: List<Park>) {
        unfilteredParks = parks
        if (locationHandler.hasLocationPermission()) {
            currentLocation = locationHandler.getLastKnownLocation()
        }
        updateState { state ->
            state.copy(
                inProgress = false,
                listItems = uiMapper.mapParks(
                    parks = parks.getFilteredParks(state.searchText),
                    currentLocation = currentLocation,
                ),
                safariAdventureUrl = SAFARI_PARK_URL,
                savannahAdventureUrl = SAVANNAH_PARK_URL,
            )
        }
    }

    private fun filterParks(searchQuery: String, toggle: Boolean) {
        val filteredParks = unfilteredParks.getFilteredParks(searchQuery)

        updateState { state ->
            state.copy(
                searchText = searchQuery,
                listItems = uiMapper.mapParks(filteredParks, currentLocation),
                isSearching = toggle,
            )
        }
    }

    private fun toggleSearchState(shouldClearSearchText: Boolean) {
        if (shouldClearSearchText) {
            filterParks(searchQuery = "", toggle = !currentState.isSearching)
        } else {
            filterParks(searchQuery = currentState.searchText, toggle = !currentState.isSearching)
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        updateState { state ->
            state.copy(
                inProgress = isLoading,
            )
        }
    }

    private fun navigateToPark(parkId: Int) {
        launchScope {
            parkRepository.setSelectedPark(parkId)
            eventBus.sendEvent(
                RootDestinationChange(destination = ParkHome(parkId)),
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun List<Park>.getFilteredParks(searchQuery: String) = filter { park ->
        park.name.contains(searchQuery.trim(), ignoreCase = true)
    }
}

private const val SAFARI_PARK_URL = "https://www.sixflags.com/wildsafariadventure"
private const val SAVANNAH_PARK_URL = "https://www.sixflags.com/savannahsunset"
