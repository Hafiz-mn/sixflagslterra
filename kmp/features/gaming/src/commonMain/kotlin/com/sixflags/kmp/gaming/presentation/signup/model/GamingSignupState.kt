package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param shouldDisableCTAs true when all CTAs should be disabled. This is in the case of the user not being at the park.
 */
@ImmutableModel
data class GamingSignupState internal constructor(
    val inProgress: Boolean,
    val registrationInProgress: Boolean,
    val content: List<GamingSignupContent>,
    val dialogState: DialogState,
    val navigationState: GamingSignupNavigation,
    val shareUrl: String,
    val shouldDisableCTAs: Boolean,
    val shouldDisplayContinueError: Boolean,
    val shouldDisplaySweepstakesError: Boolean,
) : ViewState {

    companion object {
        fun initState() = GamingSignupState(
            inProgress = false,
            registrationInProgress = false,
            content = emptyList(),
            dialogState = DialogState.None,
            navigationState = GamingSignupNavigation.None,
            shareUrl = "",
            shouldDisableCTAs = false,
            shouldDisplayContinueError = false,
            shouldDisplaySweepstakesError = false,
        )
    }
}
