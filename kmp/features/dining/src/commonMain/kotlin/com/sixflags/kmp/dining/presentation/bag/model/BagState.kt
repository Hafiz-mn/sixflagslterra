package com.sixflags.kmp.dining.presentation.bag.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel

/**
 * @param enableCTAs true when all CTAs at the footer should be enabled for action.
 * @param displayCheckoutCTA true when the checkout CTA should be displayed
*/
@ImmutableModel
data class BagState(
    val restaurantName: String,
    val bagItems: List<BagItemUiModel>,
    val showConfirmRemoveDialog: Boolean,
    val shouldNavigateBack: Boolean,
    val enableCTAs: Boolean,
    val enableDiningPassCTA: Boolean,
    val displayCheckoutCTA: Boolean,
    val orderTotals: OrderTotalUiModel,
    val hasAddedCredits: Boolean,
) : ViewState {
    internal companion object {
        fun initState() =
            BagState(
                restaurantName = "",
                bagItems = emptyList(),
                showConfirmRemoveDialog = false,
                shouldNavigateBack = false,
                enableCTAs = false,
                enableDiningPassCTA = false,
                displayCheckoutCTA = false,
                orderTotals = OrderTotalUiModel.initState(),
                hasAddedCredits = false,
            )
    }
}
