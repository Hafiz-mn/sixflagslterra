package com.sixflags.kmp.retail.presentation.shopdetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.retail.presentation.model.ShopUiModel

/**
 * @param inProgress true when data is being loaded
 * @param shop instance of [ShopUiModel] to populate the UI
 * @param shouldNavigateToWayFinding true after the `InitiateWayFinding` is dispatched
 * @param errorMessage text to show in case an error occurs
 */
@ImmutableModel
data class ShopDetailState internal constructor(
    val inProgress: Boolean,
    val shop: ShopUiModel?,
    val showWayFindingCTA: Boolean,
    val shouldNavigateToWayFinding: Boolean,
    val errorMessage: String?,
) : ViewState {
    companion object {
        fun initState() = ShopDetailState(
            inProgress = false,
            shop = null,
            showWayFindingCTA = false,
            shouldNavigateToWayFinding = false,
            errorMessage = null,
        )
    }
}
