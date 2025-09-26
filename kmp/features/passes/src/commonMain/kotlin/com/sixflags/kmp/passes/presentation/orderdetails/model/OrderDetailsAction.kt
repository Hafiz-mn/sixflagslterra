package com.sixflags.kmp.passes.presentation.orderdetails.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class OrderDetailsAction : ViewAction {

    /** Invoked when the user wants to add all order items */
    data object AddAllOrderItems : OrderDetailsAction()

    /** Invoked when the user wants to add a single order item */
    data class AddOrderItem(val id: String) : OrderDetailsAction()

    data object Retry : OrderDetailsAction()
}
