package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class DiningCategoryApiModel(val diningCategoryName: String) {
    @SerialName("Meals")
    MEAL("Meal"),

    @SerialName("Snacks")
    SNACK("Snack"),

    @SerialName("Unknown")
    UNKNOWN("Unknown"),
}
