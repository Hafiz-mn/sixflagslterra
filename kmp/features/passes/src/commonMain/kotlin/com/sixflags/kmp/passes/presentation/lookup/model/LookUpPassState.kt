package com.sixflags.kmp.passes.presentation.lookup.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class LookUpPassState internal constructor(
    val emailInput: String,
    val phoneNumberInput: String,
    val shouldEnableLookUpButton: Boolean,
    val shouldNavigateToOrders: Boolean,
    val emailValidationError: String?,
    val phoneNumberValidationError: String?,
) : ViewState {
    companion object {
        fun initState() = LookUpPassState(
            emailInput = "",
            phoneNumberInput = "",
            shouldEnableLookUpButton = false,
            shouldNavigateToOrders = false,
            emailValidationError = null,
            phoneNumberValidationError = null,
        )
    }
}
