package com.sixflags.kmp.passes.presentation.orderdetails.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true if API call to fetch all `Order`s is in progress
 * @param errorMessage Error message to be displayed if API call to fetch `Order`s fails
 * @param orderNumber order number to be displayed
 * @param orderDateText formatted date of the order to be displayed
 * @param orderItems list of order items
 * @param addedPass The model representing the pass which has been added. Null when none
 * @param shouldEnableAddAllCta true if the see all CTA should be enabled
 */
@ImmutableModel
data class OrderDetailsState internal constructor(
    val inProgress: Boolean,
    val orderNumber: String,
    val orderDateText: String,
    val orderItems: List<OrderItemUiModel>,
    val errorMessage: String?,
    val addedPass: AddedPass?,
    val shouldEnableAddAllCta: Boolean,
) : ViewState {
    companion object {
        fun initState() = OrderDetailsState(
            inProgress = false,
            errorMessage = null,
            orderNumber = "",
            orderDateText = "",
            orderItems = emptyList(),
            addedPass = null,
            shouldEnableAddAllCta = false,
        )
    }
}
