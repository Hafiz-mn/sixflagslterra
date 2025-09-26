package com.sixflags.kmp.dining.presentation.bag

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.FoodBagViewed
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.RemoveItemFromBag
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_ERROR_TOTALLOADFAIL
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.DateTimeProvider
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.bag.model.BagAction
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.CancelRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ConfirmRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.DecreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.IncreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ReloadTotals
import com.sixflags.kmp.dining.presentation.bag.model.BagState
import com.sixflags.kmp.dining.presentation.toUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

@ImmutableModel
class BagViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val bagRepository: BagRepository,
    private val restaurantRepository: RestaurantRepository,
    private val restaurantMenuHandler: RestaurantMenuHandler,
    private val uiMapper: BagUiMapper,
    private val stringResolver: StringResolver,
    private val passRepository: PassRepository,
    private val locationHandler: LocationHandler,
    private val dateTimeProvider: DateTimeProvider,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<BagState, BagAction>() {
    data class Args(
        val restaurantId: Int,
    )

    private var userIsAtPark: Boolean = false
    private lateinit var restaurant: Restaurant
    private val quantityChangeFlow = MutableSharedFlow<Unit>()
    private var getTotalsJob: Job? = null
    private var itemIdToRemove: String? = null

    init {
        observeData(args.restaurantId)
        observeQuantityChanges()
    }

    override fun initialState(): BagState = BagState.initState()

    override fun onViewAction(action: BagAction) {
        return when (action) {
            is DecreaseItemQuantity -> onDecreaseItemQty(action.lineId)
            is IncreaseItemQuantity -> onIncreaseItemQty(action.lineId)
            ConfirmRemoveItem -> onConfirmRemoveItem()
            CancelRemoveItem -> onCancelRemoveItem()
            ReloadTotals -> getMenuTotals(args.restaurantId)
        }
    }

    private fun observeData(restaurantId: Int) {
        launchScope {
            restaurant = restaurantRepository.getRestaurantById(restaurantId).result!!
            combine(
                flow = bagRepository.observeBag(),
                flow2 = restaurantMenuHandler.menuItems,
                flow3 = passRepository.observeFolios(),
                flow4 = parkRepository.observeSelectedPark().filterNotNull(),
            ) { bag, menuItems, folios, park ->
                val now = dateTimeProvider.now()
                val hasDiningPlan =
                    folios.any { folio ->
                        folio.hasActiveDiningPlan(now) && park.id in folio.parkIds
                    }
                userIsAtPark = locationHandler.isCloseToLocation(park.location)
                onDataChange(bag, menuItems, restaurant, hasDiningPlan, userIsAtPark)
            }.collect()
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeQuantityChanges() {
        launchScope {
            quantityChangeFlow.debounce(QTY_DEBOUNCE_TIMEOUT).collect {
                getMenuTotals(args.restaurantId)
            }
        }
    }

    private fun onDataChange(
        bag: Bag,
        menuItems: List<RichMenuItem>,
        restaurant: Restaurant,
        hasDiningPass: Boolean,
        userIsAtPark: Boolean,
    ) {
        val bagItemIds = bag.items.map { it.itemId }
        val hasDiningItemsInBag =
            menuItems.filter { it.id in bagItemIds }
                .any { it.diningPlanType != NONE }

        val hasAddedCredits = bag.addedCredits.isNotEmpty()
        if (hasAddedCredits && bagItemIds.isEmpty()) {
            launchScope {
                bagRepository.clearCredits()
            }
        }
        updateState { state ->
            state.copy(
                restaurantName = restaurant.name,
                bagItems = uiMapper.mapBagItems(bag, menuItems),
                // Business decision - The user should never see an empty cart. If all items have
                // been removed, we should navigate back to the previous screen.
                shouldNavigateBack = bag.items.isEmpty(),
                orderTotals =
                state.orderTotals.copy(
                    inProgress = true,
                    error = null,
                ),
                // We only enable the CTA if the user has a dining pass and at least one item
                // in the bag is eligible for dining pass
                enableDiningPassCTA = hasDiningPass && hasDiningItemsInBag,
                displayCheckoutCTA = userIsAtPark,
                hasAddedCredits = hasAddedCredits,
            )
        }
        getMenuTotals(args.restaurantId)
    }

    private fun getMenuTotals(restaurantId: Int) {
        updateState { state ->
            state.copy(
                orderTotals =
                state.orderTotals.copy(
                    inProgress = true,
                    error = null,
                ),
                enableCTAs = false,
            )
        }
        cancelCurrentTotalsJob()
        if (currentState.bagItems.isNotEmpty()) {
            getTotalsJob =
                CoroutineScope(dispatcherProvider.io()).launch {
                    combine(
                        flow = parkRepository.observeSelectedPark().filterNotNull(),
                        flow2 = passRepository.observeFolios(),
                    ) { park, folios ->
                        val folioIds = folios.filter { it.isFolioActive }.map { it.id }
                        bagRepository.calculateTotal(park.id, restaurantId, folioIds)
                            .onSuccess { bagTotals -> onTotalsCalculated(bagTotals) }
                            .onError { handleBagTotalError() }
                    }.collect()
                }
        }
    }

    private fun cancelCurrentTotalsJob() {
        getTotalsJob?.cancel()
        getTotalsJob = null
    }

    private fun onTotalsCalculated(bagTotal: BagTotal) {
        updateState { state ->
            state.copy(
                enableCTAs = true,
                orderTotals = bagTotal.toUiModel(stringResolver),
            )
        }
        logBagScreenViewedEvent()
    }

    private fun onIncreaseItemQty(itemId: String) {
        launchScope {
            bagRepository.increaseItemQty(itemId)
            quantityChangeFlow.emit(Unit)
        }
    }

    private fun onDecreaseItemQty(itemId: String) {
        val item = currentState.bagItems.first { it.lineId == itemId }
        // If the quantity is 1 then we should not decrease the quantity, but instead alert the
        // user with a dialog to confirm if they do indeed want to remove the item from the bag.
        if (item.quantity == 1) {
            itemIdToRemove = itemId
            updateState { state ->
                state.copy(showConfirmRemoveDialog = true)
            }
        } else {
            launchScope {
                bagRepository.decreaseItemQty(item.lineId)
                quantityChangeFlow.emit(Unit)
            }
        }
    }

    private fun onConfirmRemoveItem() {
        launchScope {
            // Should never get here without an [itemIdToRemove] value
            bagRepository.removeItem(itemIdToRemove!!)
            updateState { state ->
                state.copy(
                    showConfirmRemoveDialog = false,
                )
            }
        }
        logRemoveFromBagAnalyticsEvent()
    }

    private fun onCancelRemoveItem() {
        itemIdToRemove = null
        updateState { state ->
            state.copy(
                showConfirmRemoveDialog = false,
            )
        }
    }

    private fun handleBagTotalError() {
        updateState { state ->
            state.copy(
                orderTotals =
                state.orderTotals.copy(
                    inProgress = false,
                    error = stringResolver.resolve(BAG_ERROR_TOTALLOADFAIL),
                ),
                enableCTAs = false,
            )
        }
    }

    // region analytics
    private fun logRemoveFromBagAnalyticsEvent() {
        val item = currentState.bagItems.first { it.lineId == itemIdToRemove }
        val menuItem = restaurantMenuHandler.menuItems.value.first { it.id == item.itemId }
        analyticsHandler.logEvent(
            RemoveItemFromBag(
                menuItem = menuItem,
                restaurant = restaurant,
                quantity = item.quantity,
            ),
        )
    }

    private fun logBagScreenViewedEvent() {
        analyticsHandler.logEvent(
            FoodBagViewed(
                foodCount = currentState.bagItems.size.toString(),
                restaurant = restaurant,
                price = currentState.orderTotals.grandTotalText,
            ),
        )
    }
    // endregion
}

private const val QTY_DEBOUNCE_TIMEOUT = 1_500L // 1.5 seconds
