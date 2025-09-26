package com.sixflags.kmp.core.domain.restaurant.model

data class FoodOrderConfirmation(
    val orderId: String,
    val itemCount: Int,
    val orderTotal: Double,
    val paymentMethod: String,
)
