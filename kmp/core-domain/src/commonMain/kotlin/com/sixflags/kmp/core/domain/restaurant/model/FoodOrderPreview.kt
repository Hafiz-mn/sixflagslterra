package com.sixflags.kmp.core.domain.restaurant.model

data class FoodOrderPreview(
    val orderId: String,
    val orderNumber: String,
    val parkId: Int,
    val restaurantId: Int,
    val total: BagTotal,
)
