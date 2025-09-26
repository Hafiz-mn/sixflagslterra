package com.sixflags.kmp.auth.presentation.splash.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param hasLoaded - true when all content has loaded.
 * @param attemptForcedAppUpdate - true when a forced app update should be attempted
 */
@ImmutableModel
data class SplashLoadingState(
    val error: String?,
    val hasLoaded: Boolean,
    val attemptForcedAppUpdate: Boolean,
) : ViewState {
    companion object {
        fun initState() = SplashLoadingState(
            error = null,
            hasLoaded = false,
            attemptForcedAppUpdate = false,
        )
    }
}
