package com.sixflags.kmp.ride.presentation.ridelist

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.ride.RideRepository
import com.sixflags.kmp.core.domain.ride.model.RidePreview
import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.domain.ride.model.RideType.FAMILY
import com.sixflags.kmp.core.domain.ride.model.RideType.KIDS
import com.sixflags.kmp.core.domain.ride.model.RideType.THRILL
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.RideEvents
import com.sixflags.kmp.core.ui.analytics.events.RideEvents.RideSelected
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GENERAL_SEARCHQUERYRESULT_PLURAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.GENERAL_SEARCHQUERYRESULT_SINGULAR
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDES_SEARCH_NORESULT
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.extensions.filterLabelText
import com.sixflags.kmp.core.ui.extensions.toRideType
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.util.RideFilterHandler
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.ride.presentation.RideUiMapper
import com.sixflags.kmp.ride.presentation.model.RideUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.Refresh
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.SearchRides
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.ToggleRideTypeFilter
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListAction.ToggleSearch
import com.sixflags.kmp.ride.presentation.ridelist.model.RideListState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class RideListViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val rideRepository: RideRepository,
    private val uiMapper: RideUiMapper,
    private val errorHandler: ErrorHandler,
    private val rideFilterHandler: RideFilterHandler,
    private val stringResolver: StringResolver,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<RideListState, RideListAction>() {

    init {
        loadData()
    }

    private var allRides: List<RidePreview> = emptyList()

    private var observeDataJob: Job? = null

    override fun initialState(): RideListState = RideListState.initState()

    override fun onViewAction(action: RideListAction) {
        when (action) {
            is ToggleRideTypeFilter -> launchScope {
                val currentType = currentState.selectedRideType
                val selectedType = if (currentType == action.type) null else action.type
                rideFilterHandler.selectRideType(selectedType?.toRideType())
                logRideFilterEvent()
            }

            is ToggleSearch -> toggleSearchState(shouldClearSearchText = action.shouldClearSearchText)
            is SearchRides -> searchRides(
                searchQuery = action.searchQuery,
                toggle = true,
            )

            is Refresh -> loadData(isRefresh = true)
            /* is Retry */
            else -> loadData()
        }
    }

    private fun loadData(isRefresh: Boolean = false) {
        updateState { state ->
            state.copy(
                inProgress = !isRefresh,
                isRefreshing = isRefresh,
                errorMessage = null,
            )
        }

        stopObservingData()
        observeDataJob = launchScope {
            combine(
                flow = parkRepository.observeSelectedPark().filterNotNull(),
                flow2 = rideFilterHandler.selectedRideType(),
            ) { park, rideType ->
                if (allRides.isNotEmpty() && !currentState.isRefreshing) {
                    filterRides(rideType?.let { uiMapper.mapRideType(it) })
                } else {
                    onDataChanged(park, rideType)
                }
            }.collect()
        }
    }

    private fun onDataChanged(park: Park, rideType: RideType?) {
        setHeaderState(park = park)

        launchScope {
            rideRepository.getRides(
                parkId = park.id,
                filterSeasonalRides = false,
            ).onSuccess { rides -> onRidesRetrieved(rides, rideType) }
                .onError(::handleError)
        }
    }

    private fun setHeaderState(park: Park) {
        updateState { state ->
            state.copy(
                parkName = park.name,
                rideTypeFilters = listOf(THRILL, FAMILY, KIDS)
                    .map(uiMapper::mapRideTypeToFilter),
                chatUrl = park.chatUrl,
            )
        }
    }

    private fun onRidesRetrieved(rides: List<RidePreview>, rideType: RideType?) {
        allRides = rides

        val selectedRideType = if (rideType != null) {
            uiMapper.mapRideType(rideType)
        } else {
            null
        }

        filterRides(selectedRideType)
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun toggleSearchState(shouldClearSearchText: Boolean) {
        if (shouldClearSearchText) {
            searchRides(searchQuery = "", toggle = !currentState.isSearching)
        } else {
            searchRides(
                searchQuery = currentState.searchText,
                toggle = !currentState.isSearching,
            )
        }
    }

    private fun filterRides(type: RideTypeUiModel?) {
        val filteredRides = allRides.getFilteredRides(type, currentState.searchText)
        val searchCaption = if (type != null && filteredRides.isEmpty()) {
            stringResolver.resolve(
                RIDES_SEARCH_NORESULT,
                arrayOf(type.toRideType().filterLabelText(stringResolver)),
            )
        } else {
            currentState.searchCaptionText
        }

        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                searchCaptionText = searchCaption,
                rides = filteredRides,
                rideTypeFilters = state.rideTypeFilters.map { filter ->
                    filter.copy(isSelected = filter.type == type)
                },
            )
        }
    }

    private fun searchRides(searchQuery: String, toggle: Boolean) {
        val filteredRides = allRides.getFilteredRides(currentState.selectedRideType, searchQuery)

        val searchResultCount = filteredRides.count()
        val searchCaption = if (searchQuery.isNotEmpty()) {
            val stringId = when (searchResultCount) {
                0 -> RIDES_SEARCH_NORESULT
                1 -> GENERAL_SEARCHQUERYRESULT_SINGULAR
                else -> GENERAL_SEARCHQUERYRESULT_PLURAL
            }
            stringResolver.resolve(
                id = stringId,
                args = if (searchResultCount > 0) {
                    arrayOf(
                        searchResultCount.toString(),
                        searchQuery,
                    )
                } else {
                    arrayOf(searchQuery)
                },
            )
        } else {
            String()
        }

        updateState { state ->
            state.copy(
                searchText = searchQuery,
                rides = filteredRides,
                isSearching = toggle,
                searchCaptionText = searchCaption,
            )
        }
    }

    private fun List<RidePreview>.getFilteredRides(
        selectedRideType: RideTypeUiModel?,
        searchQuery: String,
    ): List<RideUiModel> {
        val selectedType = selectedRideType?.let(uiMapper::mapRideTypeUiModel)

        return filter { ride ->
            val isSelectedType = selectedRideType == null || ride.type == selectedType
            val nameMatchesQuery = searchQuery.isBlank() || ride.name.contains(
                searchQuery.trim(),
                ignoreCase = true,
            )

            isSelectedType && nameMatchesQuery
        }.map(uiMapper::mapRidePreview)
    }

    private fun stopObservingData() {
        if (observeDataJob != null) {
            observeDataJob?.cancel()
            observeDataJob = null
        }
    }

    override fun onCleared() {
        launchScope {
            rideFilterHandler.selectRideType(null)
        }
    }

    private fun logRideFilterEvent() {
        analyticsHandler.logEvent(
            RideEvents.RideFiltersApplied(
                filters = currentState.rideTypeFilters.filter { it.isSelected }
                    .joinToString { it.label },
                rideCount = currentState.rides.count(),
            ),
        )
    }

    fun sendRideSelectedAnalyticsEvent(rideId: Int) {
        val selectedRide = allRides.first { it.id == rideId }
        val event = RideSelected(
            ride = selectedRide,
            filters = currentState.rideTypeFilters.filter { it.isSelected }
                .joinToString { it.label },
            searchQuery = currentState.searchText,
        )
        analyticsHandler.logEvent(event)
    }
}
