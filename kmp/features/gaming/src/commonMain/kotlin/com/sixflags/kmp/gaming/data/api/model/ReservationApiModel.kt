package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReservationApiModel(
    @SerialName("gamerHouseReservationId")
    val id: Long,
    @SerialName("gamerHouseUser")
    val player: PlayerInfoApiModel,
    @SerialName("gamerHouseSchedulingBlock")
    val block: ReservationBlockApiModel,
    @SerialName("gamerHouseName")
    val locationName: String? = null,
)
