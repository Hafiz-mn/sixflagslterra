package com.sixflags.kmp.dining.presentation.bag.model

/**
 * Represents the current UI state of an order completion
 */
sealed class OrderCompleteState {
    /**
     * Order is not completed and is currently in some form of editing/payment state.
     */
    data object None : OrderCompleteState()

    /**
     * Order has completed successfully
     */
    data class Success(val orderId: String) : OrderCompleteState()

    /**
     * The order has failed.
     */
    data object Failed : OrderCompleteState()
}
