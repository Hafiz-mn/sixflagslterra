package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LicensePlatesRequestApiModel(
    @SerialName("licensePlate")
    val licensePlate: String?,
    @SerialName("licensePlate2")
    val licensePlate2: String?,
)
