@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.dining.presentation.bag.model

sealed class BagPaymentState {
    data object None : BagPaymentState()

    data class ProcessPayment(val token: String, val totalAmount: Double) : BagPaymentState()
}
