package com.sixflags.kmp.dining.data.model.menu

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuCategoryApiModel(
    @SerialName("name")
    val name: String,
    @SerialName("items")
    val items: List<MenuItemApiModel>,
)
