package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class GamingSignupAction : ViewAction {

    data class FieldValueChanged(
        val id: GamingSignupInputId,
        val value: String,
    ) : GamingSignupAction()

    data class UpdateSelectedPass(
        val pass: PassUiModel,
    ) : GamingSignupAction()

    data class UpdateSelectedGame(
        val type: GameTypeUiModel,
    ) : GamingSignupAction()

    data object ToggleAcceptedSweepstakesTerms : GamingSignupAction()

    data object Continue : GamingSignupAction()

    data object EnterSweepstakes : GamingSignupAction()

    /** Invoked when user navigates to slot selection screen to reset [GamingSignupState] property
     * so that backward navigation is possible*/
    data object ResetNavigationState : GamingSignupAction()
}
