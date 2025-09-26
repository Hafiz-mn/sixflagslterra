package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FolioRequestApiModel(
    @SerialName("mediaNumber")
    val mediaNumber: String,
    @SerialName("lastName")
    val lastName: String?,
)
