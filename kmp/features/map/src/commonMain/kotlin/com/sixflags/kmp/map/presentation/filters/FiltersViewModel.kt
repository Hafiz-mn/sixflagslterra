package com.sixflags.kmp.map.presentation.filters

import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.park.model.ParkMap
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.MapEvents.FiltersApplied
import com.sixflags.kmp.core.ui.analytics.events.MapEvents.FiltersOpened
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.filters.model.FilterUiModel
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ApplyFilters
import com.sixflags.kmp.map.presentation.filters.model.FiltersAction.ToggleFilter
import com.sixflags.kmp.map.presentation.filters.model.FiltersState
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.ALL
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.NONE
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.PART
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class FiltersViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val mapRepository: MapRepository,
    private val mapHandler: MapHandler,
    private val uiMapper: FiltersUiMapper,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<FiltersState, FiltersAction>() {

    override fun initialState(): FiltersState = FiltersState.initState()

    init {
        loadFilters()
    }

    private var selectedPark: Park? = null

    private fun loadFilters() {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                onParkRetrieved(park = park)
            }
        }
    }

    private suspend fun onParkRetrieved(park: Park) {
        this.selectedPark = park

        val mapId = (park.parkMap as ParkMap.Interactive).mapId
        mapRepository.generateFilters(mapId = mapId)
            .onSuccess { categories ->
                val selectedIds = mapHandler.categories().value
                val uiModels = uiMapper.mapCategories(categories, selectedIds)
                updateState { state ->
                    state.copy(
                        filters = uiModels,
                        inProgress = false,
                    )
                }
                analyticsHandler.logEvent(
                    FiltersOpened(
                        parkId = park.id,
                        parkName = park.name,
                        selectedFiltersCount = selectedIds.size,
                    ),
                )
            }
    }

    override fun onViewAction(action: FiltersAction) {
        when (action) {
            is ToggleFilter -> toggleFilter(action.filterId)
            is ApplyFilters -> applyFilters()
        }
    }

    private fun toggleFilter(filterId: Int) {
        val allFilters = currentState.filters.toMutableList()
        val toggledFilterIndex = allFilters.indexOfFirst { it.id == filterId }

        val toggledFilter = if (toggledFilterIndex == NO_INDEX) {
            allFilters.flatMap { it.children }.first { it.id == filterId }
        } else {
            allFilters[toggledFilterIndex]
        }

        val updatedFilter = updateFilter(
            allFilters = allFilters,
            toggledFilter = toggledFilter,
        )

        if (toggledFilterIndex == NO_INDEX) {
            val parentFilter = allFilters.firstOrNull { it.children.contains(toggledFilter) }
            val parentIndex = allFilters.indexOf(parentFilter)
            allFilters[parentIndex] = updatedFilter
        } else {
            allFilters[toggledFilterIndex] = updatedFilter
        }

        updateState { state ->
            state.copy(
                filters = allFilters,
            )
        }
    }

    private fun updateFilter(
        allFilters: List<FilterUiModel>,
        toggledFilter: FilterUiModel,
    ): FilterUiModel {
        fun isParentFilter() = toggledFilter.children.isNotEmpty()
        fun getParentOrNull() = allFilters.firstOrNull { it.children.contains(toggledFilter) }

        return if (isParentFilter()) {
            toggleParentFilter(toggledFilter)
        } else {
            // Toggled filter is a Child
            val parentFilter = getParentOrNull()
            if (parentFilter != null) {
                // Child has a Parent
                toggleParentAndChildFilters(parentFilter, toggledFilter)
            } else {
                // Child doesn't have a Parent (ie. it is a Parent without Children)
                val isSelected = uiMapper.toggleSelectedState(toggledFilter.isSelected)
                toggledFilter.copy(isSelected = isSelected)
            }
        }
    }

    private fun toggleParentFilter(parentFilter: FilterUiModel): FilterUiModel {
        // Update the parent and its children, then return the parent filter
        val updatedChildren = parentFilter.children.map {
            val isSelected = uiMapper.toggleSelectedState(parentFilter.isSelected)
            it.copy(isSelected = isSelected)
        }

        val isSelected = uiMapper.toggleSelectedState(parentFilter.isSelected)
        return parentFilter.copy(
            children = updatedChildren,
            isSelected = isSelected,
        )
    }

    private fun toggleParentAndChildFilters(
        parentFilter: FilterUiModel,
        toggledFilter: FilterUiModel,
    ): FilterUiModel {
        // Update the parent and its children and return the parent filter.
        val updatedChildren = parentFilter.children.map { child ->
            val isSelected = uiMapper.toggleSelectedState(child.isSelected)
            child.copy(
                isSelected = if (child.id == toggledFilter.id) isSelected else child.isSelected,
            )
        }
        val isSelected = when {
            updatedChildren.all { it.isSelected == ALL } -> ALL
            updatedChildren.any { it.isSelected == ALL } -> PART
            else -> NONE
        }
        return parentFilter.copy(
            children = updatedChildren,
            isSelected = isSelected,
        )
    }

    private fun applyFilters() {
        val selectedChildFilters = getSelectedChildFilters()
        val selectedParentFilters = getSelectedParentFilters()
        val selectedFilterNames =
            selectedChildFilters.map { it.name } + selectedParentFilters.map { it.name }
        val selectedFilterIds =
            selectedChildFilters.map { it.id } + selectedParentFilters.map { it.id }

        launchScope {
            mapHandler.postSelectedCategories(selectedFilterIds)

            analyticsHandler.logEvent(
                FiltersApplied(
                    parkId = selectedPark!!.id,
                    parkName = selectedPark!!.name,
                    appliedFilters = selectedFilterNames,
                ),
            )

            updateState { state ->
                state.copy(
                    shouldNavigateBackToMap = true,
                )
            }
        }
    }

    private fun getSelectedChildFilters(): List<FilterUiModel> {
        return currentState.filters
            .filter { it.isSelected != NONE }
            .flatMap { it.children }
            .filter { it.isSelected == ALL }
    }

    private fun getSelectedParentFilters(): List<FilterUiModel> {
        return currentState.filters
            .filter { it.children.isEmpty() }
            .filter { it.isSelected == ALL }
    }
}

private const val NO_INDEX = -1
