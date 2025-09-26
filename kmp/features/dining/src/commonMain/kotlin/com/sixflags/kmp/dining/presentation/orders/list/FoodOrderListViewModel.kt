package com.sixflags.kmp.dining.presentation.orders.list

import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderListAction
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderListState
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapMerge

@ImmutableModel
class FoodOrderListViewModel internal constructor(
    private val foodOrderRepository: FoodOrderRepository,
    private val uiMapper: FoodOrderListUiMapper,
    private val parkRepository: ParkRepository,
) : SalientViewModel<FoodOrderListState, FoodOrderListAction>() {
    init {
        loadData()
    }

    override fun initialState(): FoodOrderListState = FoodOrderListState.initState()

    override fun onViewAction(action: FoodOrderListAction) = Unit

    private fun loadData() {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }
        launchScope {
            parkRepository.observeSelectedPark().filterNotNull().flatMapMerge { park ->
                foodOrderRepository.observeFoodOrders(park.id)
            }.collect(::onOrdersRetrieved)
        }
    }

    private fun onOrdersRetrieved(orders: List<FoodOrder>) {
        updateState { state ->
            state.copy(
                inProgress = false,
                items = uiMapper.mapFoodOrders(orders.sortedByDescending { it.orderDate }),
            )
        }
    }
}
