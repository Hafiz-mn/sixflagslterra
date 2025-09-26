package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiningCreditApiModel(
    @SerialName("diningActivityId")
    val id: String,
    @SerialName("folioId")
    val folioId: String,
    @SerialName("diningCategory")
    val diningCategory: DiningCategoryApiModel? = null,
    @SerialName("tenderType")
    val tenderType: String,
    @SerialName("asdpType")
    val asdpType: DiningCategoryApiModel? = null,
)
