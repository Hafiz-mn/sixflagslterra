package com.sixflags.kmp.dining.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal enum class CuisineApiModel {
    @SerialName("CuisineTypeAmerican")
    AMERICAN,

    @SerialName("CuisineTypeMexican")
    MEXICAN,

    @SerialName("CuisineTypeItalian")
    ITALIAN,

    @SerialName("CuisineTypeHealthy")
    HEALTHY,

    @SerialName("CuisineTypeIceCreamSweets")
    SWEETS,

    @SerialName("CuisineTypeSnacksBeverages")
    SNACKS,

    @SerialName("CuisineTypeBarsAdultBeverages")
    BAR,

    @SerialName("CuisineTypeAsian")
    ASIAN,

    @SerialName("CuisineTypeClassicMeals")
    CLASSIC,

    @SerialName("CuisineTypeCoffeeAndOther")
    CAFE,

    @SerialName("CuisineTypeSeafood")
    SEAFOOD,

    @SerialName("Unknown")
    UNKNOWN,
}
