package com.sixflags.kmp.dining.domain.model

import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.soywiz.klock.DateTime

data class FoodOrder(
    val orderId: String,
    val orderNumber: String,
    val parkId: Int,
    val restaurantId: Int,
    val restaurantName: String,
    val restaurantImage: String?,
    val items: List<FoodOrderItem>,
    val total: BagTotal,
    val status: FoodOrderStatus,
    val statusText: String,
    val orderDate: DateTime,
)
