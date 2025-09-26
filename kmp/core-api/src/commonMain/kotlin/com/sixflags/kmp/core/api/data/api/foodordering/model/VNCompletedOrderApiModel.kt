package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNCompletedOrderApiModel(
    @SerialName("location")
    val foodLocation: VNFoodLocationApiModel?, // In order history this returns null
    @SerialName("items")
    val items: List<VNCompletedOrderItemApiModel>,
    @SerialName("total")
    val orderTotals: VNOrderTotalApiModel,
    @SerialName("orderId")
    val orderId: String,
    @SerialName("orderStatus")
    val orderStatus: String,
    @SerialName("orderDisplayStatus")
    val orderDisplayStatus: String,
    @SerialName("orderNumber")
    val orderNumber: String?, // Can be null for orders that have failed.
    @SerialName("orderDate")
    val orderDate: String,
    @SerialName("arrivalTime")
    val arrivalTime: ArrivalTimeApiModel?, // In order history this param is null
)
