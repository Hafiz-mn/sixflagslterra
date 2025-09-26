package com.sixflags.kmp.ride.presentation.ridelist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
enum class RideStatusUiModel {

    OPEN,

    CLOSED,

    TEMPORARILY_CLOSED,

    CLOSED_FOR_SEASON,

    TEMPORARILY_CLOSED_DUE_TO_WEATHER,

    COMING_SOON,
}
