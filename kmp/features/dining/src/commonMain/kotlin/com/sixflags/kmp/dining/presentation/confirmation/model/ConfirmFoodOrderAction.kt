package com.sixflags.kmp.dining.presentation.confirmation.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ConfirmFoodOrderAction : ViewAction {

    /** Invoked when the continue to payment action is clicked */
    data object StartPayment : ConfirmFoodOrderAction()

    /** Invoked when the payment SDK is dismissed without processing a payment */
    data object CancelPayment : ConfirmFoodOrderAction()

    /** Invoked when the Braintree SDK has completed the payment and returns a [paymentNonce] and [paymentType] */
    data class CompleteOrder(val paymentNonce: String, val paymentType: String) : ConfirmFoodOrderAction()

    /** Invoked when the Braintree SDK has failed. [cause] should be the message retrieved from the SDK */
    data class PaymentFailed(val cause: String?) : ConfirmFoodOrderAction()

    /** Invoked when the bag totals are to be recalculated */
    data object ReloadTotals : ConfirmFoodOrderAction()
}
