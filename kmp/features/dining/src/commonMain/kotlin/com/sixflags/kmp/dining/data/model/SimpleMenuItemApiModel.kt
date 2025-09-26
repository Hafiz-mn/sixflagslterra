package com.sixflags.kmp.dining.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SimpleMenuItemApiModel(
    @SerialName("name")
    val name: String,
    @SerialName("menuItemType")
    val menuItemType: String,
)
