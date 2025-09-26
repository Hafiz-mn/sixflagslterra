package com.sixflags.kmp.retail.presentation.shoplist

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.retail.presentation.RetailUiMapper
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListAction.Retry
import com.sixflags.kmp.retail.presentation.shoplist.model.ShopListState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class ShopListViewModel internal constructor(
    private val parkRepository: ParkRepository,
    private val retailRepository: RetailRepository,
    private val uiMapper: RetailUiMapper,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val wayFindingHandler: WayFindingHandler,
) : SalientViewModel<ShopListState, ShopListAction>() {

    override fun initialState() = ShopListState.initState()

    override fun onViewAction(action: ShopListAction) {
        when (action) {
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.locationLat,
                action.locationLong,
                action.id,
            )

            is Retry -> loadData()
            /** ResetNavigationState */
            else -> resetNavigationState()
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
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                retailRepository.getSortedShops(parkId = park.id)
                    .onSuccess { shops -> onShopsRetrieved(park, shops) }.onError(::handleError)
            }
        }
    }

    private suspend fun onShopsRetrieved(park: Park, shops: List<Shop>) {
        val userIsInPark =
            park.hasInteractiveMap() && locationHandler.isCloseToLocation(park.location)
        val titleText = uiMapper.createShopsTitle(park)
        val uiModels = uiMapper.mapShops(shops = shops, showWayFindingCTA = userIsInPark)
        updateState { state ->
            state.copy(
                inProgress = false,
                titleText = titleText,
                shops = uiModels,
            )
        }
    }

    private fun initiateWayFinding(
        locationName: String,
        locationLat: Double,
        locationLong: Double,
        id: Int,
    ) {
        val location = WayFindingLocation(
            name = locationName,
            latitude = locationLat,
            longitude = locationLong,
            id = id.toString(),
        )
        launchScope {
            wayFindingHandler.startWayFinding(to = location)
        }
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = true,
            )
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(
                shouldNavigateToWayFinding = false,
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
}
