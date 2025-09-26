package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class DateTimeRangeApiModel(
    @SerialName("validFrom")
    val startDateTime: String,
    @SerialName("validTo")
    val endDateTime: String,
)
