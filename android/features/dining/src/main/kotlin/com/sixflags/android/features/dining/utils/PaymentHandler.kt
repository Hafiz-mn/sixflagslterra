package com.sixflags.android.features.dining.utils

import androidx.fragment.app.FragmentActivity
import com.braintreepayments.api.DropInClient
import com.braintreepayments.api.DropInListener
import com.braintreepayments.api.DropInPaymentMethod
import com.braintreepayments.api.DropInPaymentMethod.GOOGLE_PAY
import com.braintreepayments.api.DropInRequest
import com.braintreepayments.api.DropInResult
import com.braintreepayments.api.GooglePayRequest
import com.braintreepayments.api.UserCanceledException
import com.google.android.gms.wallet.TransactionInfo
import com.google.android.gms.wallet.WalletConstants

object PaymentHandler {

    fun handlePayment(
        activity: FragmentActivity,
        dropInClient: DropInClient,
        orderAmount: Double,
        onPaymentSuccess: (nonce: String, paymentMethod: DropInPaymentMethod) -> Unit,
        onPaymentFailed: (Exception) -> Unit,
        onPaymentCancelled: () -> Unit,
    ) {
        val request = DropInRequest().apply {
            googlePayRequest = provideGooglePayRequest(orderAmount)
            isPayPalDisabled = true
        }
        dropInClient.setListener(
            object : DropInListener {
                override fun onDropInFailure(error: Exception) {
                    if (error is UserCanceledException) {
                        onPaymentCancelled()
                    } else {
                        onPaymentFailed(error)
                    }
                }

                override fun onDropInSuccess(dropInResult: DropInResult) {
                    processDropInResult(dropInResult, onPaymentSuccess, onPaymentFailed)
                }
            },
        )
        dropInClient.fetchMostRecentPaymentMethod(activity) { dropInResult, _ ->
            when (dropInResult?.paymentMethodType) {
                GOOGLE_PAY -> {
                    dropInClient.launchDropIn(request)
                }
                null -> {
                    dropInClient.launchDropIn(request)
                }
                else -> {
                    processDropInResult(dropInResult, onPaymentSuccess, onPaymentFailed)
                }
            }
        }
    }

    private fun processDropInResult(
        dropInResult: DropInResult,
        onPaymentSuccess: (nonce: String, paymentMethod: DropInPaymentMethod) -> Unit,
        onPaymentFailed: (Exception) -> Unit,
    ) {
        val nonce = dropInResult.paymentMethodNonce?.string
        val type = dropInResult.paymentMethodType
        if (!nonce.isNullOrEmpty() && type != null) {
            onPaymentSuccess(nonce, type)
        } else {
            onPaymentFailed(IllegalStateException("Payment has failed"))
        }
    }

    private fun provideGooglePayRequest(amount: Double): GooglePayRequest =
        GooglePayRequest().apply {
            transactionInfo = TransactionInfo.newBuilder()
                .setTotalPrice(amount.toString())
                .setTotalPriceStatus(WalletConstants.TOTAL_PRICE_STATUS_FINAL)
                .setCurrencyCode("USD")
                .build()
            isBillingAddressRequired = false
        }
}
