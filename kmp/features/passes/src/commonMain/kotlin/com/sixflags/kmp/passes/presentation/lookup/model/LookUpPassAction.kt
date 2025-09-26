package com.sixflags.kmp.passes.presentation.lookup.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class LookUpPassAction : ViewAction {
    data class SetEmail(val email: String) : LookUpPassAction()

    data class SetPhoneNumber(val phoneNumber: String) : LookUpPassAction()

    data object LookUpPass : LookUpPassAction()

    /** Invoked when user navigates to orders screen to reset [LookUpPassState] property
     * so that backward navigation is possible*/
    data object ResetNavigationState : LookUpPassAction()
}
