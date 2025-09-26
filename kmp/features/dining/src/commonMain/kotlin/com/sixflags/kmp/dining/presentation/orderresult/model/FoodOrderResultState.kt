package com.sixflags.kmp.dining.presentation.orderresult.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.dining.presentation.model.BagTotalState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel

/**
 * @param orderId - The UUID of the order in the database. Not a user friendly identifier
 * @param orderNumber - The order number as provided by Venue Next. User can use this to identify their order with the vendor
 */
@ImmutableModel
data class FoodOrderResultState(
    val inProgress: Boolean,
    val restaurantName: String,
    val headerText: String,
    val primaryCTAText: String,
    val secondaryCTAText: String,
    val orderId: String,
    val orderNumber: String,
    @Deprecated("Deprecated in favor of [orderTotals]")
    val totals: BagTotalState,
    val orderTotals: OrderTotalUiModel,
    val error: String?,
    val showSecondaryCTA: Boolean,
) : ViewState {
    val isError: Boolean
        get() = error != null
    companion object {
        fun initState() = FoodOrderResultState(
            inProgress = true,
            restaurantName = "",
            headerText = "",
            primaryCTAText = "",
            secondaryCTAText = "",
            orderId = "",
            orderNumber = "",
            totals = BagTotalState.initState(),
            error = null,
            showSecondaryCTA = false,
            orderTotals = OrderTotalUiModel.initState(),
        )
    }
}
