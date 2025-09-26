package com.sixflags.android.core.ui.payments

import com.braintreepayments.api.ClientTokenCallback
import com.braintreepayments.api.ClientTokenProvider

/**
 * A class constructed to bridge the communication of the token retrieved from the API in KMM
 * to the Braintree SDK. The braintree SDK can take a [ClientTokenProvider] that will invoke
 * [getClientToken] when the token is required by the SDK.
 */
class PaymentTokenHandler : ClientTokenProvider {

    private var cachedToken: String? = null

    override fun getClientToken(callback: ClientTokenCallback) {
        cachedToken?.run { callback.onSuccess(this) }
            ?: callback.onFailure(IllegalStateException("Payment token is not present"))
    }

    fun cacheToken(token: String) {
        cachedToken = token
    }
}
