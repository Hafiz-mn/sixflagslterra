package com.sixflags.kmp.show.presentation.showlist

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.show.ShowRepository
import com.sixflags.kmp.core.domain.show.model.ShowPreview
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ShowEvents.ShowsListViewed
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.show.presentation.ShowUiMapper
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel
import com.sixflags.kmp.show.presentation.model.ShowUiModel
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.Retry
import com.sixflags.kmp.show.presentation.showlist.model.ShowListAction.SelectShowTypeFilter
import com.sixflags.kmp.show.presentation.showlist.model.ShowListState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class ShowListViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val showRepository: ShowRepository,
    private val uiMapper: ShowUiMapper,
    private val errorHandler: ErrorHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<ShowListState, ShowListAction>() {
    override fun initialState() = ShowListState.initState()

    private var allShows: List<ShowPreview> = emptyList()

    override fun onViewAction(action: ShowListAction) {
        when (action) {
            is SelectShowTypeFilter -> filterRides(action.type)
            is Retry -> loadData()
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
            parkRepository
                .observeSelectedPark()
                .filterNotNull()
                .collect { park ->
                    updateState { state ->
                        state.copy(titleText = uiMapper.createShowListTitle(park))
                    }

                    showRepository.getShowsByStartTime(parkId = park.id)
                        .onSuccess { shows -> onShowsRetrieved(park, shows) }.onError(::handleError)
                }
        }
    }

    private fun filterRides(type: ShowTypeUiModel?) {
        val filtersShows = allShows.getFilteredShows(type)

        updateState { state ->
            state.copy(
                shows = filtersShows,
                showTypeFilters = state.showTypeFilters.map { filter ->
                    filter.copy(isSelected = filter.type == type)
                },
            )
        }
    }

    private fun onShowsRetrieved(park: Park, shows: List<ShowPreview>) {
        allShows = shows

        val filterTypes = allShows.associateBy { it.type }.keys
        val filters = uiMapper.createShowListFilters(filterTypes)
        val uiModels = shows.getFilteredShows(null)

        updateState { state ->
            state.copy(
                inProgress = false,
                shows = uiModels,
                showTypeFilters = filters,
            )
        }

        analyticsHandler.logEvent(
            ShowsListViewed(
                parkId = park.id,
                parkName = park.name,
            ),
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

    private fun List<ShowPreview>.getFilteredShows(
        selectedShowType: ShowTypeUiModel?,
    ): List<ShowUiModel> {
        val selectedType = selectedShowType?.let(uiMapper::mapShowTypeUiModel)

        return filter { show ->
            selectedType == null || show.type == selectedType
        }.map(uiMapper::mapShowPreview)
    }
}
