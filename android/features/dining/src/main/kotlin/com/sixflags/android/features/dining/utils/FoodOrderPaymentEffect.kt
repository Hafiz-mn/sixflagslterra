package com.sixflags.android.features.dining.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.sixflags.android.core.ui.payments.LocalDropInClient
import com.sixflags.android.core.ui.payments.PaymentTokenHandler
import com.sixflags.kmp.core.ui.presentation.core.LocalActivity
import com.sixflags.kmp.dining.presentation.bag.model.BagPaymentState
import org.koin.androidx.compose.get

@Composable
fun FoodOrderPaymentEffect(
    paymentState: BagPaymentState,
    onSuccess: (paymentNonce: String, paymentType: String) -> Unit,
    onFailed: (error: String?) -> Unit,
    onCancelled: () -> Unit,
) {
    val activity = LocalActivity.current
    val tokenProvider = get<PaymentTokenHandler>()
    val dropInClient = LocalDropInClient.current
    LaunchedEffect(paymentState) {
        if (paymentState is BagPaymentState.ProcessPayment) {
            tokenProvider.cacheToken(paymentState.token)
            PaymentHandler.handlePayment(
                activity = activity,
                dropInClient = dropInClient,
                orderAmount = paymentState.totalAmount,
                onPaymentFailed = { exception -> onFailed(exception.localizedMessage) },
                onPaymentCancelled = onCancelled,
                onPaymentSuccess = { nonce, type ->
                    val paymentTypeName = activity.getString(type.localizedName)
                    onSuccess(nonce, paymentTypeName)
                },
            )
        }
    }
}
