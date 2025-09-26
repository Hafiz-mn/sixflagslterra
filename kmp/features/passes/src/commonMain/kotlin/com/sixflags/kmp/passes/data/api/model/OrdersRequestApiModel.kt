package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class OrdersRequestApiModel(
    @SerialName("email")
    val email: String,
    @SerialName("phone")
    val phone: String,
)
