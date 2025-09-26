package com.sixflags.kmp.dining.presentation.orders.detail.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class FoodOrderDetailAction : ViewAction {

    data object StartWayFinding : FoodOrderDetailAction()
}
