package com.sixflags.kmp.passes.presentation.gaming.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class GamingPassDetailAction : ViewAction {

    data object CancelPass : GamingPassDetailAction()
}
