package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GamingReserveTimeRequestApiModel(
    @SerialName("user")
    val player: PlayerInfoApiModel,
    @SerialName("parkId")
    val parkId: Int,
    @SerialName("stationType")
    val stationType: Int,
    @SerialName("timeslot")
    val timeslot: String,
)
