package com.sixflags.kmp.ride.presentation.ridedetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class RideStatValue(
    val type: RideStatType,
    val label: String,
    val value: String,
)
