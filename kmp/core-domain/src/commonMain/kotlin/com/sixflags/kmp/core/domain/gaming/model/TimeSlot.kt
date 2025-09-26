package com.sixflags.kmp.core.domain.gaming.model

import com.soywiz.klock.DateTime

data class TimeSlot(
    val id: Int,
    val startTime: DateTime,
    val endTime: DateTime,
    val stationType: Int,
    val slotsAvailable: Int,
)
