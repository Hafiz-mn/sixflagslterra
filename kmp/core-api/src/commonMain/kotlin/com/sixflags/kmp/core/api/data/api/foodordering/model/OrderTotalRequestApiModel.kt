package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderTotalRequestApiModel(
    @SerialName("bag")
    val bag: VNOrderApiModel,
)
