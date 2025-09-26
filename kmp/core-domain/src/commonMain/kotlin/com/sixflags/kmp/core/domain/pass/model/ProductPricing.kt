package com.sixflags.kmp.core.domain.pass.model

sealed class ProductPricing(open val totalPrice: Double) {

    data class OneOff(override val totalPrice: Double) : ProductPricing(totalPrice)

    /**
     * @param totalPrice The total price if being bought up front without a subscription
     * @param downPayment the amount to be paid as the initial payment of a monthly subscription
     * @param monthlyPrice the amount to be paid each month of the subscription
     */
    data class Monthly(
        override val totalPrice: Double,
        val downPayment: Double,
        val monthlyPrice: Double,
    ) : ProductPricing(totalPrice)
}
