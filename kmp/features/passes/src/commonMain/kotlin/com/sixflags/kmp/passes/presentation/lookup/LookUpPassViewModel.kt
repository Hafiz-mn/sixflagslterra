package com.sixflags.kmp.passes.presentation.lookup

import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_INVALIDEMAIL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.ERROR_DEFAULT_INVALIDPHONENUMBER
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.ResetNavigationState
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetEmail
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassAction.SetPhoneNumber
import com.sixflags.kmp.passes.presentation.lookup.model.LookUpPassState

@ImmutableModel
class LookUpPassViewModel internal constructor(
    private val stringResolver: StringResolver,
) : SalientViewModel<LookUpPassState, LookUpPassAction>() {

    override fun initialState(): LookUpPassState = LookUpPassState.initState()

    override fun onViewAction(action: LookUpPassAction) {
        when (action) {
            is SetEmail -> setEmail(action.email)
            is SetPhoneNumber -> setPhoneNumber(action.phoneNumber)
            is ResetNavigationState -> resetNavigationState()
            /* LookUpPass */
            else -> lookUpPass()
        }
    }

    private fun setEmail(email: String) {
        updateState { state ->
            state.copy(
                emailInput = email,
                // Update LookUpPass button state
                shouldEnableLookUpButton =
                email.isNotEmpty() && currentState.phoneNumberInput.isNotEmpty(),
            )
        }
    }

    private fun setPhoneNumber(phoneNumber: String) {
        updateState { state ->
            state.copy(
                phoneNumberInput = phoneNumber.filter { it.isDigit() },
                // Update LookUpPass button state
                shouldEnableLookUpButton =
                phoneNumber.isNotEmpty() && currentState.emailInput.isNotEmpty(),
            )
        }
    }

    private fun lookUpPass() {
        val isValidEmail = currentState.emailInput.isValidEmail()
        val isValidPhone = currentState.phoneNumberInput.isValidPhone()

        updateState { state ->
            state.copy(
                shouldNavigateToOrders = isValidEmail && isValidPhone,
                emailValidationError =
                if (isValidEmail) null else stringResolver.resolve(ERROR_DEFAULT_INVALIDEMAIL),
                phoneNumberValidationError =
                if (isValidPhone) null else stringResolver.resolve(ERROR_DEFAULT_INVALIDPHONENUMBER),
            )
        }
    }

    private fun resetNavigationState() {
        updateState { state ->
            state.copy(
                shouldNavigateToOrders = false,
            )
        }
    }
}
