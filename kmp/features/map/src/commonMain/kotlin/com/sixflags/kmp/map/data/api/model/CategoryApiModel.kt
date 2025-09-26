package com.sixflags.kmp.map.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class CategoryApiModel(
    @SerialName("catId")
    val id: Int,
    @SerialName("name")
    val name: String,
    @SerialName("parent")
    val parentId: Int,
    @SerialName("hidden")
    val isHidden: Int,
)
