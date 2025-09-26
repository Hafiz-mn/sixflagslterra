package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TenderApiModel(
    @SerialName("tenderType")
    val tenderType: String?,
    @SerialName("amountInCents")
    val amountInCents: Long,
)
