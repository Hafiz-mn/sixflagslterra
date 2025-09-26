package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class DiningPassAction : ViewAction {
    /**
     * Applies a credit to the eligible items
     */
    data class ApplyCredit(val eligibleItemsUiModel: EligibleItemsUiModel) : DiningPassAction()

    /**
     * Removes a credit from the eligible items
     */
    data class RemoveCredit(val eligibleItemsUiModel: EligibleItemsUiModel) : DiningPassAction()

    /**
     * Selects a credit to apply to the eligible items
     */

    data class SelectCredit(val creditDetailsUiModel: CreditDetailsUiModel) : DiningPassAction()

    /**
     * Clears all the credits applied to the eligible items
     */
    data object ClearCredits : DiningPassAction()

    data object DismissPassHolderSheet : DiningPassAction()

    /** Invoked when done applying dining pass credits to log analytics event*/
    data object ApplyDiningPassComplete : DiningPassAction()
}
