package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class EComOrdersApiModel(
    @SerialName("orders")
    val orders: List<EComOrderApiModel>,
)

@Serializable
internal class EComOrderApiModel(
    @SerialName("vendorOrderNumber")
    val number: String,
    @SerialName("orderDate")
    val date: String,
)
