package com.sixflags.kmp.passes.presentation.mypasses.model

import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class MyPassesAction : ViewAction {

    data class FilterPasses(val filter: PassFilter) : MyPassesAction()

    data object Refresh : MyPassesAction()

    data class AddToWallet(val folioId: String) : MyPassesAction()

    data class UpdateLicensePlate(
        val redeemableId: String,
        val licensePlate: String?,
        val licensePlate2: String?,
    ) : MyPassesAction()

    data class ValidateSpeedyLicensePlate(val folioId: String?) : MyPassesAction()

    data class UpdateLicensePlateFormInput(val licenseFormInput: FormInput<EditLicensePlateInputId>) :
        MyPassesAction()

    data class OpenSpeedyDialog(val mediaNumber: String, val navigateToSeasonUrl: () -> Unit) : MyPassesAction()

    data class DisplayRemovePassDialog(val folioId: String) : MyPassesAction()

    data class OnLicensePlateTextChange(
        val editLicensePlateInputId: EditLicensePlateInputId,
        val licensePlate: String,
    ) : MyPassesAction()
}
