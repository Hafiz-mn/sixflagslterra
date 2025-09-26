package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BagItemApiModel(
    @SerialName("uuid")
    val uuid: String,
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("modifiers")
    val modifiers: List<BagItemApiModel>? = null,
    @SerialName("modifierType")
    val type: String? = null,
    @SerialName("dining")
    val diningCredits: List<DiningCreditApiModel>? = null,
)
