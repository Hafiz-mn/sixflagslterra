package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BraintreeTokenApiModel(
    @SerialName("braintreeClientToken")
    val token: String,
)
