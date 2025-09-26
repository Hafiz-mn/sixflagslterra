package com.sixflags.kmp.core.domain.restaurant.model

/**
 * A Dining Pass credit that has been added to a bag, that has not yet completed the checkout/payment
 * flow.
 *
 * @param indexedLineItemId The bag item lineItemId with the quantity index appended. (ex. 1564484//1 or 1564484//2).
 *                          This is so we can identify between credits that are applied to each quantity
 *                          of a bag item. A bag can have 1 line item with a quantity of 3, but only
 *                          one of those items gets a credit applied to it.
 */
data class BagDiningCredit(
    val creditId: String,
    val folioId: String,
    val indexedLineItemId: String,
    val creditType: DiningPlanType,
    val creditItemId: String,
)
