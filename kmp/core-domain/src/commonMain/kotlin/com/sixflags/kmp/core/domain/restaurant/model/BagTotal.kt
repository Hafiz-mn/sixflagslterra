package com.sixflags.kmp.core.domain.restaurant.model

/**
 * @param subTotal The total of all the items in the cart
 * @param discount Any discount applied by promos / member benefits
 * @param tax The tax amount for the order
 * @param tenders Any existing payments made by way of dining pass credits
 * @param totalDue The remaining balance due to be paid on the order
 */
data class BagTotal(
    val subTotal: Double,
    val discount: Double,
    val tax: Double,
    val tenders: Double,
    val surcharge: Double,
    val totalDue: Double,
)
