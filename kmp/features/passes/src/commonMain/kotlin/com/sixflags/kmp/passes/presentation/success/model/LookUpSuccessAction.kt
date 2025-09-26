package com.sixflags.kmp.passes.presentation.success.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class LookUpSuccessAction : ViewAction {
    data object ContinueToPark : LookUpSuccessAction()
}
