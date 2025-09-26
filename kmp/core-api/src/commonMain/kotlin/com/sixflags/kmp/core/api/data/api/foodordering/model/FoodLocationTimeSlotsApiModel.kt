package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoodLocationTimeSlotsApiModel(
    @SerialName("drupalRestaurantId")
    val restaurantId: Int,
    @SerialName("arrivalTimes")
    val arrivalTimes: List<ArrivalTimeApiModel>,
)
