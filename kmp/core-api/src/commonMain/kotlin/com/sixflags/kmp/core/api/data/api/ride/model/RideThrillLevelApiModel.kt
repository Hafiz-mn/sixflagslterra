package com.sixflags.kmp.core.api.data.api.ride.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class RideThrillLevelApiModel {
    @SerialName("ThrillLevelMax")
    MAX,

    @SerialName("ThrillLevelModerate")
    MODERATE,

    @SerialName("ThrillLevelMild")
    MILD,
}
