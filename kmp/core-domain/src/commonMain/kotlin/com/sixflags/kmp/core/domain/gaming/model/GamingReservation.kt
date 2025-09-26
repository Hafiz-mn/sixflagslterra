package com.sixflags.kmp.core.domain.gaming.model

import com.soywiz.klock.DateTime

data class GamingReservation(
    val id: Long,
    val player: PlayerInfo,
    val startTime: DateTime,
    val endTime: DateTime,
    val stationType: Int,
    val location: String?,
)
