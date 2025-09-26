package com.sixflags.kmp.passes.presentation.orders.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class OrdersAction : ViewAction {
    data object Retry : OrdersAction()
}
