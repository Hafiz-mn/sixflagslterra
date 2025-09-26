package com.sixflags.kmp.retail.presentation.shopdetail.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ShopDetailAction : ViewAction {

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val locationLat: Double,
        val locationLong: Double,
        val id: Int,
    ) : ShopDetailAction()

    /** Invoked to reset [ShopDetailState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : ShopDetailAction()

    data object Retry : ShopDetailAction()
}
