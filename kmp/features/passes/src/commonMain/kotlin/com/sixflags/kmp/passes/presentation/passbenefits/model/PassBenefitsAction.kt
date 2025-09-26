package com.sixflags.kmp.passes.presentation.passbenefits.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class PassBenefitsAction : ViewAction {
    data object AddToWallet : PassBenefitsAction()
    data class OnRemovePass(val folioId: String) : PassBenefitsAction()
    data class DisplayRemovePassDialog(val folioId: String) : PassBenefitsAction()
    data class ParkSelected(val parkId: Int) : PassBenefitsAction()
}
