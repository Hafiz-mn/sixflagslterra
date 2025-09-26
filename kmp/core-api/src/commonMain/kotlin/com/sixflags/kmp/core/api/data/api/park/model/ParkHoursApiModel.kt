package com.sixflags.kmp.core.api.data.api.park.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParkHoursApiModel(
    @SerialName("open")
    val openDateTime: String,
    @SerialName("close")
    val closeDateTime: String,
    @SerialName("operatingDate")
    val operatingDate: String,
    @SerialName("tzIndicator")
    val timezoneId: String,
)
