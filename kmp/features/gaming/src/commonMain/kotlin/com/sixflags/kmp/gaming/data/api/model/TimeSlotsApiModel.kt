package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TimeSlotsApiModel(
    @SerialName("gamerHouseTimeSlots")
    val timeSlots: List<TimeSlotApiModel>,
)

@Serializable
data class TimeSlotApiModel(
    @SerialName("gamerHouseSchedulingBlockId")
    val id: Int,
    @SerialName("startTime")
    val startTime: String,
    @SerialName("endTime")
    val endTime: String,
    @SerialName("stationType")
    val stationType: Int,
    @SerialName("numberAvailable")
    val numberAvailable: Int,
)
