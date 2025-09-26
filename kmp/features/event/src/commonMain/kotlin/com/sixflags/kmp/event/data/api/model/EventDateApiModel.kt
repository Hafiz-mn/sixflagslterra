package com.sixflags.kmp.event.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventDateApiModel(
    @SerialName("eventStart")
    val startTime: String,
    @SerialName("eventEnd")
    val endTime: String,
)
