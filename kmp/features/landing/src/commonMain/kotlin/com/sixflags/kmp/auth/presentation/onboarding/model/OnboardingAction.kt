package com.sixflags.kmp.auth.presentation.onboarding.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class OnboardingAction : ViewAction {

    /** Invoked on press of the continue button on each onboarding screen **/
    data object Continue : OnboardingAction()

    /** Invoked when the app notification permission flow has completed **/
    data object NotificationPermComplete : OnboardingAction()

    /** Invoked when the app location permission flow has completed **/
    data object LocationPermComplete : OnboardingAction()
}
