package com.sixflags.kmp.passes.presentation.buypass.detail.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class BuyPassDetailAction : ViewAction {

    @Deprecated("No longer needed since purchaseUrl is in [PassProduct] model")
    data class PurchasePass(val passId: String) : BuyPassDetailAction()

    @Deprecated("Will no longer be needed without [PurchasePass]")
    data object ClearUrl : BuyPassDetailAction()

    data object Retry : BuyPassDetailAction()
}
