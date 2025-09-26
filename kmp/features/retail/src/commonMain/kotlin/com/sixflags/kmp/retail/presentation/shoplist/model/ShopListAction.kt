package com.sixflags.kmp.retail.presentation.shoplist.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ShopListAction : ViewAction {

    /** Invoked when way finding _to_ a location needs to be queued up */
    data class InitiateWayFinding(
        val locationName: String,
        val locationLat: Double,
        val locationLong: Double,
        val id: Int,
    ) : ShopListAction()

    /** Invoked to reset [ShopListState] when a user initiates way finding and goes to the Map */
    data object ResetNavigationState : ShopListAction()

    data object Retry : ShopListAction()
}
