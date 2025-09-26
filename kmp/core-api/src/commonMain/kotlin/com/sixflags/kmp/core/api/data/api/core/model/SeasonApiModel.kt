package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeasonApiModel(
    @SerialName("isff")
    val isFrightFest: Boolean,
    @SerialName("iship")
    val isHolidayInPark: Boolean,
)
