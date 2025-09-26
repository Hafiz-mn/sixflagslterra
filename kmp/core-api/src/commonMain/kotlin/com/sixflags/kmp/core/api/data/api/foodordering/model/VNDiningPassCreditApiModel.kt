package com.sixflags.kmp.core.api.data.api.foodordering.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNDiningPassCreditApiModel(
    @SerialName("diningActivityId")
    val creditId: String,
    @SerialName("diningCategory")
    val diningPlanType: DiningCategoryApiModel,
    @SerialName("tenderType")
    val tenderType: String,
    @SerialName("amountInCents")
    val value: Int? = null,
    @SerialName("usedOn")
    val usedOn: String? = null,
    @SerialName("currentServerTime")
    val currentServerTime: String,
    @SerialName("availability")
    val availability: String,
    @SerialName("delayTime")
    val delayTime: String,
    @SerialName("delayTimeLocked")
    val delayTimeLocked: Boolean,
    @SerialName("isUnlimited")
    val isUnlimited: Boolean,
)
