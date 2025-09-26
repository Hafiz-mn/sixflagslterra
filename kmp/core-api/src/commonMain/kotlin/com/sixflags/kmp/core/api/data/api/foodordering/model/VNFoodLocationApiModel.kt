package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNFoodLocationApiModel(
    @SerialName("drupalRestaurantId")
    val restaurantId: Int,
    @SerialName("drupalParkId")
    val parkId: Int,
)
