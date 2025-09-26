package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FolioPreviewApiModel(
    @SerialName("folioId")
    val folioId: String,
    @SerialName("activeMediaNumber")
    val activeMediaNumber: String,
)
