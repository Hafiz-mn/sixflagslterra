package com.sixflags.kmp.passes.presentation.buypass.list.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class BuyPassAction : ViewAction {
    data object Retry : BuyPassAction()
}
