package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ApplyCreditAction : ViewAction {

    /** Invoked when the done credit CTA is clicked to confirm a pass holder selection **/
    data object ConfirmSelection : ApplyCreditAction()

    data class ToggleCredit(val itemId: String) : ApplyCreditAction()
}
