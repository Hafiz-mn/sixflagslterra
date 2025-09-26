package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNCompletedOrderModifierApiModel(
    @SerialName("uuid")
    val id: String? = null, // Weirdly, this is not returned on the /history API response.
    @SerialName("name")
    val name: String,
    @SerialName("currentPriceInCents")
    val currentPriceInCents: Int,
)
