package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageApiModel(
    @SerialName("1440")
    val imageUrl: String? = null,
    @SerialName("1080")
    val thumbnailUrl: String? = null,
)
