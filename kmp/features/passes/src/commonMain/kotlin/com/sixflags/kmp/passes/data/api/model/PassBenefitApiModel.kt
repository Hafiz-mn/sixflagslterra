package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PassBenefitApiModel(
    @SerialName("text")
    val text: String,
    @SerialName("included")
    val included: Boolean,
)
