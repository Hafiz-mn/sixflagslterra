package com.sixflags.kmp.dining.presentation.orders.detail

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERDETAIL_HEADER_TEXT
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderDetailAction
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderDetailState
import com.sixflags.kmp.dining.presentation.toUiModel
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class FoodOrderDetailViewModel internal constructor(
    args: Args,
    private val foodOrderRepository: FoodOrderRepository,
    private val restaurantRepository: RestaurantRepository,
    private val errorHandler: ErrorHandler,
    private val stringResolver: StringResolver,
    private val wayFindingHandler: WayFindingHandler,
    private val locationHandler: LocationHandler,
    private val uiMapper: FoodOrderDetailUiMapper,
    private val parkRepository: ParkRepository,
) : SalientViewModel<FoodOrderDetailState, FoodOrderDetailAction>() {

    data class Args(
        val orderId: String,
    )

    private var restaurant: Restaurant? = null

    init {
        loadData(args.orderId)
    }

    override fun initialState(): FoodOrderDetailState = FoodOrderDetailState.initState()

    override fun onViewAction(action: FoodOrderDetailAction) {
        // Currently only one view action in this feature.
        when (action) {
            else -> startWayFinding()
        }
    }

    private fun loadData(orderId: String) {
        updateState { state -> state.copy(inProgress = true) }

        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                val isUserInPark = locationHandler.isCloseToLocation(park.location)
                updateState { state ->
                    state.copy(
                        showDirectionsCta = isUserInPark,
                    )
                }
            }
        }

        launchScope {
            foodOrderRepository.observeOrderById(orderId).collect {
                it.onSuccess { order -> onOrderRetrieved(order) }.onError(::handleError)
            }
        }
    }

    private suspend fun onOrderRetrieved(order: FoodOrder) {
        restaurantRepository.getRestaurantById(order.restaurantId)
            .onSuccess { restaurant -> renderOrder(order, restaurant) }.onError(::handleError)
    }

    private fun renderOrder(order: FoodOrder, restaurant: Restaurant) {
        this.restaurant = restaurant
        updateState { state ->
            state.copy(
                inProgress = false,
                restaurantName = order.restaurantName,
                headerText = stringResolver.resolve(
                    id = FOODORDERDETAIL_HEADER_TEXT,
                    args = arrayOf(order.orderNumber),
                ),
                statusText = order.statusText,
                orderTotals = order.total.toUiModel(stringResolver),
                items = uiMapper.mapOrderItems(order.items),
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun startWayFinding() {
        restaurant?.run {
            launchScope {
                wayFindingHandler.startWayFinding(
                    WayFindingLocation(
                        name = name,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        id = id.toString(),
                    ),
                )
            }
        }
    }
}
