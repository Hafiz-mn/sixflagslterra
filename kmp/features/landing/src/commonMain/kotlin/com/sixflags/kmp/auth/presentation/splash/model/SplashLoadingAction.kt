package com.sixflags.kmp.auth.presentation.splash.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class SplashLoadingAction : ViewAction {

    /** Invoked in case splash screen data loading needs to be retried */
    data object Retry : SplashLoadingAction()

    /** Invoked to skip updating the app and instead just loading data and proceeding */
    data object SkipAppUpdate : SplashLoadingAction()
}
