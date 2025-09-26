package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PassPricesApiModel(
    @SerialName("downPayment")
    val downPayment: Double?,
    @SerialName("monthlyPrice")
    val monthlyPrice: Double?,
    @SerialName("currentPrice")
    val currentPrice: Double,
)
