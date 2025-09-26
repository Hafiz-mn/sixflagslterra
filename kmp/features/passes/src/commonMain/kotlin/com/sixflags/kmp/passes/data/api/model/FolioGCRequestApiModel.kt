package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class FolioGCRequestApiModel(
    @SerialName("mediaNumber") var mediaNumber: String = "",
    @SerialName("lastName") var lastName: String? = "",
    @SerialName("parkId") var parkId: String = "",
)
