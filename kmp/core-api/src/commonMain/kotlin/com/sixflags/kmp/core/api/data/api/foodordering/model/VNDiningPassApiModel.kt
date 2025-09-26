package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNDiningPassesApiModel(
    @SerialName("diningActivities")
    val diningPasses: List<VNDiningPassApiModel>,
    @SerialName("eligibleItems")
    val eligibleItems: List<VNDiningPassEligibleItems>,
)

@Serializable
data class VNDiningPassApiModel(
    @SerialName("folioId")
    val folioId: String,
    @SerialName("diningDetails")
    val credits: List<VNDiningPassCreditApiModel>,
    @SerialName("name")
    val folioName: String?,
    @SerialName("passType")
    val passType: String,
)

@Serializable
data class VNDiningPassEligibleItems(
    @SerialName("quantity")
    val quantity: Int,
    @SerialName("name")
    val name: String,
    @SerialName("priceInCents")
    val currentPriceInCents: Long,
    @SerialName("uuid")
    val uuid: String,
    @SerialName("asdpType")
    val diningPlanType: String,
)
