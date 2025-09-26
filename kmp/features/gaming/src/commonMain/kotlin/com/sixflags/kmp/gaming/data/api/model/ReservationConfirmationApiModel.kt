package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReservationConfirmationApiModel(
    @SerialName("gamerHouseReservationId")
    val id: Long,
    @SerialName("gamerHouseSchedulingBlockId")
    val blockId: Int,
    @SerialName("startTime")
    val startTime: String,
    @SerialName("endTime")
    val endTime: String,
    @SerialName("stationType")
    val stationType: Int,
    @SerialName("gamerHouseId")
    val gamerHouseId: Int,
    @SerialName("gamerHouseName")
    val locationName: String,
    @SerialName("parkId")
    val parkId: Int,
)
