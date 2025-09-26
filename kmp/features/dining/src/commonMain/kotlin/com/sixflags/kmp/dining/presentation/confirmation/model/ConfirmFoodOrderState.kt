package com.sixflags.kmp.dining.presentation.confirmation.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.dining.presentation.bag.model.BagItemUiModel
import com.sixflags.kmp.dining.presentation.bag.model.BagPaymentState
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel

data class ConfirmFoodOrderState(
    val inProgress: Boolean,
    val restaurantName: String,
    val bagItems: List<BagItemUiModel>,
    val orderState: OrderCompleteState,
    val orderTotals: OrderTotalUiModel,
    val paymentState: BagPaymentState,
) : ViewState {
    companion object {
        fun initState() = ConfirmFoodOrderState(
            inProgress = false,
            restaurantName = "",
            bagItems = emptyList(),
            orderState = OrderCompleteState.None,
            orderTotals = OrderTotalUiModel.initState(),
            paymentState = BagPaymentState.None,
        )
    }
}
