package com.sixflags.kmp.core.api.data.api.ride.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RideStatusApiModel {

    @SerialName("AttractionStatusOpen")
    OPEN,

    @SerialName("AttractionStatusClosed")
    CLOSED,

    @SerialName("AttractionStatusTemporarilyClosed")
    TEMPORARILY_CLOSED,

    @SerialName("AttractionStatusClosedForSeason")
    CLOSED_FOR_SEASON,

    @SerialName("AttractionStatusTemporarilyClosedDueToWeather")
    TEMPORARILY_CLOSED_DUE_TO_WEATHER,

    @SerialName("AttractionStatusComingSoon")
    COMING_SOON,
}
