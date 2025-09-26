package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OptionalLocationApiModel(
    @SerialName("latitude")
    val latitude: Double? = null,
    @SerialName("longitude")
    val longitude: Double? = null,
)

fun OptionalLocationApiModel.toLocationApiModel(): LocationApiModel? {
    return if (latitude != null && longitude != null) {
        LocationApiModel(latitude, longitude)
    } else {
        null
    }
}
