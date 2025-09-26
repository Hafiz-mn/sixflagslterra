package com.sixflags.kmp.dining.presentation.confirmation

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderConfirmation
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.CheckoutStarted
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.OrderConfirmationViewed
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.OrderReviewViewed
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_ERROR_PAYMENTFAILED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_ERROR_TOTALLOADFAIL
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.bag.BagUiMapper
import com.sixflags.kmp.dining.presentation.bag.model.BagPaymentState
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Failed
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Success
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CancelPayment
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CompleteOrder
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.PaymentFailed
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.ReloadTotals
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.StartPayment
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderState
import com.sixflags.kmp.dining.presentation.toUiModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

class ConfirmFoodOrderViewModel internal constructor(
    private val args: Args,
    private val bagRepository: BagRepository,
    private val restaurantRepository: RestaurantRepository,
    private val restaurantMenuHandler: RestaurantMenuHandler,
    private val bagUiMapper: BagUiMapper,
    private val stringResolver: StringResolver,
    private val analyticsHandler: AnalyticsHandler,
    private val parkRepository: ParkRepository,
    private val errorHandler: ErrorHandler,
) : SalientViewModel<ConfirmFoodOrderState, ConfirmFoodOrderAction>() {

    data class Args(
        val restaurantId: Int,
    )

    private lateinit var restaurant: Restaurant

    init {
        loadData(args.restaurantId)
    }

    override fun initialState(): ConfirmFoodOrderState = ConfirmFoodOrderState.initState()

    override fun onViewAction(action: ConfirmFoodOrderAction) {
        return when (action) {
            ReloadTotals -> onReloadTotal()
            StartPayment -> onStartPayment()
            CancelPayment -> onPaymentCancelled()
            is CompleteOrder -> onCompleteOrder(action.paymentNonce, action.paymentType)
            is PaymentFailed -> onPaymentFailed(action.cause)
        }
    }

    private fun loadData(restaurantId: Int) {
        launchScope {
            restaurant = restaurantRepository.getRestaurantById(restaurantId).result!!
            calculateOrderTotals()
            combine(
                flow = bagRepository.observeBag(),
                flow2 = restaurantMenuHandler.menuItems,
            ) { bag, menuItems ->
                onDataChange(bag, menuItems)
            }.collect()
        }
    }

    private fun onDataChange(
        bag: Bag,
        menuItems: List<RichMenuItem>,
    ) {
        updateState { state ->
            state.copy(
                restaurantName = restaurant.name,
                bagItems = bagUiMapper.mapBagItems(bag, menuItems, prefixQty = true),
            )
        }
    }

    private fun onReloadTotal() {
        launchScope { calculateOrderTotals() }
    }

    private suspend fun calculateOrderTotals() {
        bagRepository.getCurrentOrderTotals()
            .onSuccess { bagTotals -> onTotalsCalculated(bagTotals) }
            .onError { handleBagTotalError() }
    }

    private suspend fun onTotalsCalculated(bagTotal: BagTotal) {
        updateState { state ->
            state.copy(
                orderTotals = bagTotal.toUiModel(stringResolver),
            )
        }
        logScreenView(bagTotal.totalDue)
    }

    private fun handleBagTotalError() {
        updateState { state ->
            state.copy(
                orderTotals = state.orderTotals.copy(
                    inProgress = false,
                    error = stringResolver.resolve(BAG_ERROR_TOTALLOADFAIL),
                ),
            )
        }
    }

    private fun onStartPayment() {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }

        logCheckoutStartedAnalyticsEvent()

        // If the totals are 0, no payment is required and we can proceed to complete the order
        val total = CURRENCY_REGEX.find(currentState.orderTotals.grandTotalText)!!.value.toDouble()
        if (total == 0.0) {
            onCompleteOrder(paymentNonce = null, paymentType = null)
        } else {
            getPaymentToken()
        }
    }

    private fun getPaymentToken() {
        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                bagRepository.getPaymentToken(park.id, args.restaurantId)
                    .onSuccess { token -> onPaymentTokenRetrieved(token) }
                    .onError(::handleError)
            }
        }
    }

    private fun onPaymentTokenRetrieved(token: String) {
        val total = CURRENCY_REGEX.find(currentState.orderTotals.grandTotalText)!!.value.toDouble()
        updateState { state ->
            state.copy(
                paymentState = BagPaymentState.ProcessPayment(token, total),
            )
        }
    }

    private fun onCompleteOrder(paymentNonce: String?, paymentType: String?) {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }
        launchScope {
            bagRepository.completeOrder(restaurant, paymentNonce, paymentType)
                .onSuccess {
                    logOrderConfirmationScreenView(it)
                    onOrderCompleted(it.orderId)
                    bagRepository.clearBag()
                }.onError {
                    onOrderFailed()
                    bagRepository.clearBag()
                }
        }
    }

    private fun onOrderCompleted(orderId: String) {
        updateState { state ->
            state.copy(
                inProgress = false,
                orderState = Success(orderId),
            )
        }
    }

    private fun onOrderFailed() {
        updateState { state ->
            state.copy(
                inProgress = false,
                orderState = Failed,
            )
        }
    }

    private fun onPaymentFailed(cause: String?) {
        updateState { state ->
            state.copy(
                paymentState = BagPaymentState.None,
                orderTotals = state.orderTotals.copy(
                    error = cause ?: stringResolver.resolve(BAG_ERROR_PAYMENTFAILED),
                ),
                inProgress = false,
            )
        }
    }

    private fun onPaymentCancelled() {
        updateState { state ->
            state.copy(
                paymentState = BagPaymentState.None,
                inProgress = false,
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                orderTotals = state.orderTotals.copy(
                    error = errorHandler.getErrorMessage(error),
                ),
            )
        }
    }

    private fun logCheckoutStartedAnalyticsEvent() {
        analyticsHandler.logEvent(
            CheckoutStarted(
                foodCount = currentState.bagItems.size.toString(),
                restaurant = restaurant,
                totalPrice = currentState.orderTotals.grandTotalText,
            ),
        )
    }

    private suspend fun logScreenView(orderTotal: Double) {
        val bagItems = bagRepository.getBag().result?.items.orEmpty()
        analyticsHandler.logEvent(
            OrderReviewViewed(
                foodCount = bagItems.count().toString(),
                restaurant = restaurant,
                totalPrice = orderTotal.toString(),
            ),
        )
    }

    private fun logOrderConfirmationScreenView(orderConfirmation: FoodOrderConfirmation) {
        analyticsHandler.logEvent(
            OrderConfirmationViewed(
                foodCount = orderConfirmation.itemCount.toString(),
                restaurant = restaurant,
                totalPrice = orderConfirmation.orderTotal.toString(),
                paymentMethod = orderConfirmation.paymentMethod,
                orderId = orderConfirmation.orderId,
            ),
        )
    }
}

private val CURRENCY_REGEX = Regex("""\d*\.?\d+""")
