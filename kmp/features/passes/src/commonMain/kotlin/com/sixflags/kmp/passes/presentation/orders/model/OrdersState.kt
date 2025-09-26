package com.sixflags.kmp.passes.presentation.orders.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true if API call to fetch all `Order`s is in progress
 * @param errorMessage Error message to be displayed if API call to fetch `Order`s fails
 * @param orders list of `Order`s
 */
@ImmutableModel
data class OrdersState internal constructor(
    val inProgress: Boolean,
    val orders: List<OrderUiModel>,
    val errorMessage: String?,
) : ViewState {
    companion object {
        fun initState() = OrdersState(
            inProgress = false,
            errorMessage = null,
            orders = emptyList(),
        )
    }
}
