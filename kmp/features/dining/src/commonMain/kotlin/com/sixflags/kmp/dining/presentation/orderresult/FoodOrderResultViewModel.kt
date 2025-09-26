package com.sixflags.kmp.dining.presentation.orderresult

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderPreview
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.model.WayFindingLocation
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ACTION_GETDIRECTIONS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ACTION_VIEWORDER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_ERROR_GENERAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_HEADER_CONFIRMED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERRESULT_HEADER_ERROR
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.WayFindingHandler
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.presentation.orderresult.model.FoodOrderResultAction
import com.sixflags.kmp.dining.presentation.orderresult.model.FoodOrderResultState
import com.sixflags.kmp.dining.presentation.toUiModel

@ImmutableModel
class FoodOrderResultViewModel internal constructor(
    args: Args,
    private val foodOrderRepository: FoodOrderRepository,
    private val restaurantRepository: RestaurantRepository,
    private val stringResolver: StringResolver,
    private val wayFindingHandler: WayFindingHandler,
) : SalientViewModel<FoodOrderResultState, FoodOrderResultAction>() {

    data class Args(
        val restaurantId: Int,
        val orderId: String?,
    )

    private var restaurant: Restaurant? = null

    init {
        loadData(args)
    }

    override fun initialState(): FoodOrderResultState = FoodOrderResultState.initState()

    override fun onViewAction(action: FoodOrderResultAction) {
        // We currently only have one view action, so not implementing a when statement
        // in order to increase unit test coverage
        startWayFinding()
    }

    private fun loadData(args: Args) {
        launchScope {
            restaurantRepository.getRestaurantById(args.restaurantId).onSuccess { restaurant ->
                this@FoodOrderResultViewModel.restaurant = restaurant
                setRestaurantName(restaurant.name)
                loadOrderDetail(args.orderId)
            }.onError { loadOrderDetail(args.orderId) }
        }
    }

    private suspend fun loadOrderDetail(orderId: String?) {
        if (orderId != null) {
            foodOrderRepository.getFoodOrderPreview(orderId).onSuccess(::onOrderRetrieved)
        } else {
            renderErrorState()
        }
    }

    private fun setRestaurantName(name: String) {
        updateState { state ->
            state.copy(
                restaurantName = name,
            )
        }
    }

    private fun onOrderRetrieved(order: FoodOrderPreview) {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = null,
                headerText = stringResolver.resolve(FOODORDERRESULT_HEADER_CONFIRMED),
                secondaryCTAText = stringResolver.resolve(FOODORDERRESULT_ACTION_VIEWORDER),
                primaryCTAText = stringResolver.resolve(FOODORDERRESULT_ACTION_GETDIRECTIONS),
                showSecondaryCTA = true,
                orderId = order.orderId,
                orderNumber = order.orderNumber,
                orderTotals = order.total.toUiModel(stringResolver),
            )
        }
    }

    private fun renderErrorState() {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = stringResolver.resolve(FOODORDERRESULT_ERROR_GENERAL),
                primaryCTAText = "",
                headerText = stringResolver.resolve(FOODORDERRESULT_HEADER_ERROR),
                secondaryCTAText = "",
                showSecondaryCTA = false,
            )
        }
    }

    private fun startWayFinding() {
        if (restaurant != null) {
            launchScope {
                wayFindingHandler.startWayFinding(
                    to = WayFindingLocation(
                        name = restaurant!!.name,
                        latitude = restaurant!!.location.latitude,
                        longitude = restaurant!!.location.longitude,
                        id = restaurant!!.id.toString(),
                    ),
                )
            }
        }
    }
}
