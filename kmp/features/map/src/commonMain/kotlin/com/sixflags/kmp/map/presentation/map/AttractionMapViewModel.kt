package com.sixflags.kmp.map.presentation.map

import com.sixflags.kmp.core.domain.map.MapRepository
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.app.ParkUrlProvider
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.map.presentation.MapHandler
import com.sixflags.kmp.map.presentation.map.model.AttractionMapAction
import com.sixflags.kmp.map.presentation.map.model.AttractionMapState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

/**
 * Created by SixFlags on 27 August, 2025.
 * Copyright ©2025 SixFlags. All rights reserved.
 */
@Suppress("LongParameterList", "TopLevelPropertyNaming", "UnusedPrivateProperty")
@ImmutableModel
class AttractionMapViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val mapRepository: MapRepository,
    private val locationHandler: LocationHandler,
    private val wayFindingHandler: WayFindingHandler,
    private val mapHandler: MapHandler,
    private val errorHandler: ErrorHandler,
    private val uiMapper: MapUiMapper,
) : SalientViewModel<AttractionMapState, AttractionMapAction>() {

    private var currentBaseMapUrl: String = ""
    private var wayFindingJob: Job? = null

    override fun initialState(): AttractionMapState {
        return AttractionMapState.initState()
    }

    override fun onViewAction(action: AttractionMapAction) {
        when (action) {
            AttractionMapAction.NoAction -> {}
        }
    }

    init {
        launchScope {
            setupMap()
        }
    }

    private suspend fun setupMap() {
        try {
            parkRepository.observeSelectedPark().filterNotNull()
                .combine(wayFindingHandler.locations()) { park, wayFindingLocation ->
                    Pair(park, wayFindingLocation)
                }.collect { (park, wayFindingLocation) ->
                    handleParkAndWayFindingData(park, wayFindingLocation)
                }
        } catch (e: Exception) {
            updateState { it.copy(error = errorHandler.getErrorMessage(e), isLoading = false) }
        }
    }

    private suspend fun handleParkAndWayFindingData(
        park: Park,
        wayFindingLocation: WayFindingLocation?,
    ) {
        val parkId = park.id
        val parkAttractionMapId = ParkUrlProvider.getParkMapIdMap(parkId)

        parkAttractionMapId?.let { mapId ->
            // Check if user is in the park
            val isUserInPark = try {
                locationHandler.isCloseToLocation(park.location)
            } catch (e: Exception) {
                // Handle case where location check fails (no permission, etc.)
                false
            }

            // Construct base URL with or without off-park
            currentBaseMapUrl = if (isUserInPark) {
                "$BASE_ATTRACTION_WEB_URL$mapId/$parkId"
            } else {
                "$BASE_ATTRACTION_WEB_URL$mapId/$parkId/off-park"
            }

            val finalMapUrl = if (wayFindingLocation != null) {
                constructMapUrlForWayFinding(currentBaseMapUrl, wayFindingLocation)
            } else {
                currentBaseMapUrl
            }

            // Single state update with all data
            updateState { state ->
                state.copy(
                    mapUrl = finalMapUrl,
                    isLoading = false,
                    error = null,
                    isWayFindingActive = wayFindingLocation != null,
                    isUserInPark = isUserInPark,
                )
            }
        } ?: run {
            updateState { state ->
                state.copy(
                    error = "Map ID not found for park: $parkId",
                    isLoading = false,
                )
            }
        }
    }

    private fun constructMapUrlForWayFinding(
        baseUrl: String,
        location: WayFindingLocation,
    ): String {
        val fimsId = location.id
        return "$baseUrl?fimsId=$fimsId&beginNavigation=true"
    }

    override fun onCleared() {
        super.onCleared()
        wayFindingJob?.cancel()
    }

    companion object {
        private const val BASE_ATTRACTION_WEB_URL = "https://main.dpku1yl3zpmrq.amplifyapp.com/"
    }
}
