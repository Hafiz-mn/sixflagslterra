package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MenuRequestBodyApiModel(
    @SerialName("drupalParkId")
    val parkId: Int,
    @SerialName("drupalRestaurantId")
    val restaurantId: Int,
    @SerialName("timeSlot")
    val timeSlot: String? = null,
)
