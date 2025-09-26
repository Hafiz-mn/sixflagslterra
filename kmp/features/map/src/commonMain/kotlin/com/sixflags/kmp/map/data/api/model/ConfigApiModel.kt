package com.sixflags.kmp.map.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class ConfigApiModel(
    @SerialName("mapName")
    val name: String,
    @SerialName("centerLat")
    val centerLat: Double,
    @SerialName("centerLng")
    val centerLong: Double,
)
