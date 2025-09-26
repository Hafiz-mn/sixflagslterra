package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CouponDetailApiModel(
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String,
    @SerialName("displayDate")
    val displayDate: String?,
    @SerialName("category")
    val category: String,
    @SerialName("terms")
    val terms: String,
    @SerialName("validAt")
    val validParkIds: List<Int>,
    @SerialName("validDates")
    val validDates: List<DateTimeRangeApiModel>,
)
