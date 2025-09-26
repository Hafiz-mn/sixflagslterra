package com.sixflags.kmp.passes.presentation.coupons.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class CouponsAction : ViewAction {
    data object Refresh : CouponsAction()
}
