package com.sixflags.kmp.retail.presentation.shopdetail

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.retail.RetailRepository
import com.sixflags.kmp.core.domain.retail.model.Shop
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.ShopEvents
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.retail.presentation.RetailUiMapper
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.InitiateWayFinding
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailAction.Retry
import com.sixflags.kmp.retail.presentation.shopdetail.model.ShopDetailState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class ShopDetailViewModel internal constructor(
    val args: Args,
    private val parkRepository: ParkRepository,
    private val retailRepository: RetailRepository,
    private val uiMapper: RetailUiMapper,
    private val errorHandler: ErrorHandler,
    private val locationHandler: LocationHandler,
    private val wayFindingHandler: WayFindingHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<ShopDetailState, ShopDetailAction>() {

    override fun initialState() = ShopDetailState.initState()

    data class Args(
        val shopId: Int,
    )

    override fun onViewAction(action: ShopDetailAction) {
        when (action) {
            is InitiateWayFinding -> initiateWayFinding(
                action.locationName,
                action.locationLat,
                action.locationLong,
                id = action.id,
            )

            is Retry -> observeData(args.shopId)
            /** ResetNavigationState */
            else -> resetNavigationState()
        }
    }

    init {
        observeData(args.shopId)
    }

    private fun observeData(shopId: Int) {
        updateState { state ->
            state.copy(
                inProgress = true,
                errorMessage = null,
            )
        }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                retailRepository.getShop(shopId = shopId)
                    .onSuccess { shop -> onShopRetrieved(park, shop) }.onError(::handleError)
            }
        }
    }

    private suspend fun onShopRetrieved(park: Park, shop: Shop) {
        val userIsInPark =
            park.hasInteractiveMap() && locationHandler.isCloseToLocation(park.location)
        updateState { state ->
            state.copy(
                inProgress = false,
                showWayFindingCTA = userIsInPark,
                shop = uiMapper.mapShop(
                    shop = shop,
                    showWayFindingCTA = userIsInPark,
                ),
            )
        }
        logShopDetailViewedEvent(
            shopId = currentState.shop?.id.toString(),
            shopName = currentState.shop?.name.toString(),
        )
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

    private fun logShopDetailViewedEvent(shopId: String, shopName: String) {
        analyticsHandler.logEvent(
            ShopEvents.ShopDetailsViewed(
                shopId = shopId,
                shopName = shopName,
            ),
        )
    }
}
