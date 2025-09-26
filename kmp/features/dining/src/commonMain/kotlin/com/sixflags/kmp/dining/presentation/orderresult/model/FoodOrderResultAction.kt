package com.sixflags.kmp.dining.presentation.orderresult.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class FoodOrderResultAction : ViewAction {

    data object StartWayFinding : FoodOrderResultAction()
}
