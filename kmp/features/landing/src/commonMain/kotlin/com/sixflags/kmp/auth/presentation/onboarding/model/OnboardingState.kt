package com.sixflags.kmp.auth.presentation.onboarding.model

import com.sixflags.kmp.auth.domain.onboarding.model.ValuePropStep
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress - will emit [true] when the onboarding is completed and awaiting a response
 *                     from the location manager. In some rare cases there is a short delay here.
 * @param shouldRequestNotificationPerms - true when the screen should present the user with a
 *                                         notification permission request
 * @param shouldRequestLocationPerms - true when the screen should present the user with a location
 *                                     permission request.
 */
@ImmutableModel
data class OnboardingState internal constructor(
    val inProgress: Boolean,
    val currentValuePropIndex: Int,
    val valuePropSteps: List<ValuePropStep>,
    val shouldRequestNotificationPerms: Boolean,
    val shouldRequestLocationPerms: Boolean,
) : ViewState {

    companion object {
        fun initValue() = OnboardingState(
            inProgress = false,
            currentValuePropIndex = 0,
            valuePropSteps = emptyList(),
            shouldRequestNotificationPerms = false,
            shouldRequestLocationPerms = false,
        )
    }
}
