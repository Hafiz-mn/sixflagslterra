package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FolioOrderApiModel(
    @SerialName("folioId")
    val folioId: String,
    @SerialName("lineItems")
    val items: List<FolioOrderItemApiModel>,
    @SerialName("sourceParkId")
    val homeParkId: Int,
    @SerialName("firstName")
    val firstName: String?,
    @SerialName("lastName")
    val lastName: String?,
    @SerialName("mediaNumber")
    val mediaNumber: String,
)
