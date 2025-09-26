package com.sixflags.kmp.dining.presentation.bag.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class BagAction : ViewAction {

    /** Invoked when a single item in the bags decrease quantity is clicked */
    data class DecreaseItemQuantity(val lineId: String) : BagAction()

    /** Invoked when a single item in the bags increase quantity is clicked */
    data class IncreaseItemQuantity(val lineId: String) : BagAction()

    /** Invoked when the confirm action is clicked on the remove item confirmation dialog */
    data object ConfirmRemoveItem : BagAction()

    /** Invoked when the cancel action is clicked on the remove item confirmation dialog */
    data object CancelRemoveItem : BagAction()

    data object ReloadTotals : BagAction()
}
