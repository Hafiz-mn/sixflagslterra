package com.sixflags.kmp.core.api.data.api.ride.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RideTypeApiModel {
    @SerialName("RideTypeThrill")
    THRILL,

    @SerialName("RideTypeFamily")
    FAMILY,

    @SerialName("RideTypeKids")
    KIDS,

    @SerialName("RideTypeFFRide")
    FRIGHT_FEST,

    @SerialName("RideTypeWater")
    WATER,

    @SerialName("RideTypeMazes")
    MAZE,

    @SerialName("RideTypeScarezone")
    SCARY,

    @SerialName("RideTypeHIPRide")
    HIP,

    @SerialName("RideTypeHolidayAttraction")
    HOLIDAY_ATTRACTION,
}
