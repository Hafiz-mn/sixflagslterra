package com.sixflags.kmp.core.domain.gaming.model

import com.soywiz.klock.DateTime

data class ReservationConfirmation(
    val id: Long,
    val blockId: Int,
    val startTime: DateTime,
    val endTime: DateTime,
    val stationType: Int,
    val gamerHouseId: Int,
    val gamerHouseName: String,
    val parkId: Int,
)
