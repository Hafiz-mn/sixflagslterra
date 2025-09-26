package com.sixflags.kmp.core.api.data.api.ride.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RideAttributesApiModel(
    @SerialName("duration")
    val duration: String? = null,
    @SerialName("elevation")
    val elevation: String? = null,
    @SerialName("introduced")
    val introduced: String? = null,
    @SerialName("manufacturer")
    val manufacturer: String? = null,
    @SerialName("top Speed")
    val topSpeed: String? = null,
    @SerialName("track Length")
    val trackLength: String? = null,
)
