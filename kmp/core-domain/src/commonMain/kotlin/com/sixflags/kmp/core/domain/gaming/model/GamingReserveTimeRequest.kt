package com.sixflags.kmp.core.domain.gaming.model

data class GamingReserveTimeRequest(
    val player: PlayerInfo,
    val parkId: Int,
    val stationType: Int,
    val timeslot: String,
)
