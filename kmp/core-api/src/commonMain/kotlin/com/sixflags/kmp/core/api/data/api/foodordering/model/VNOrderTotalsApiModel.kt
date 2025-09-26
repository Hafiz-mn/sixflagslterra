package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNOrderTotalsApiModel(
    @SerialName("total")
    val total: VNOrderTotalApiModel,
    @SerialName("bag")
    val order: VNOrderApiModel,
)

@Serializable
data class VNOrderTotalApiModel(
    @SerialName("subTotalInCents")
    val subTotal: Long,
    @SerialName("discountInCents")
    val discount: Long,
    @SerialName("taxesInCents")
    val taxes: Long,
    @SerialName("tendersInCents")
    val tenders: Long,
    @SerialName("serviceChargeInCents")
    val surcharge: Long? = null,
    @SerialName("totalDueInCents")
    val totalDue: Long,
)
