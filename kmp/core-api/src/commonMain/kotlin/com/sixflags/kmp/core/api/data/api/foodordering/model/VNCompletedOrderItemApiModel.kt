package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNCompletedOrderItemApiModel(
    @SerialName("uuid")
    val id: String? = null, // Weirdly, this is not returned on the /history API response.
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("modifiers")
    val modifiers: List<VNCompletedOrderModifierApiModel>,
    @SerialName("name")
    val name: String,
    @SerialName("currentPriceInCents")
    val currentPriceInCents: Int,
)
