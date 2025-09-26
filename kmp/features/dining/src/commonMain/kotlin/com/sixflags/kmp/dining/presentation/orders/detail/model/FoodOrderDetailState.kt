package com.sixflags.kmp.dining.presentation.orders.detail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.dining.presentation.model.BagTotalState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel

@ImmutableModel
data class FoodOrderDetailState(
    val inProgress: Boolean,
    val error: String?,
    val restaurantName: String,
    val headerText: String,
    val statusText: String,
    val items: List<FoodOrderItemUiModel>,
    @Deprecated("Removed in favor of [orderTotals]")
    val totalState: BagTotalState,
    val orderTotals: OrderTotalUiModel,
    val showDirectionsCta: Boolean,
) : ViewState {
    companion object {
        fun initState() = FoodOrderDetailState(
            inProgress = false,
            error = null,
            restaurantName = "",
            headerText = "",
            statusText = "",
            items = emptyList(),
            totalState = BagTotalState.initState(),
            showDirectionsCta = false,
            orderTotals = OrderTotalUiModel.initState(),
        )
    }
}
