package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class OrderItemsApiModel(
    @SerialName("orderDate")
    val orderDate: String,
    @SerialName("vendorOrderNumber")
    val orderNumber: String,
    @SerialName("foliosInOrder")
    val folios: List<FolioOrderApiModel>,
)
