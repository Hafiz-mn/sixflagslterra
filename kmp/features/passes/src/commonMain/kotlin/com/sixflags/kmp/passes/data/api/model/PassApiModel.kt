package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PassesApiModel(
    @SerialName("passes")
    val passes: List<PassApiModel>,
)

@Serializable
internal data class PassApiModel(
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String,
    @SerialName("accessoId")
    val accessoId: String,
    @SerialName("benefits")
    val benefits: List<PassBenefitApiModel>,
    @SerialName("prices")
    val prices: PassPricesApiModel,
    @SerialName("accessoUrl")
    val purchaseUrl: String,
)
