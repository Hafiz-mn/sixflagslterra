package com.sixflags.kmp.dining.data.model.menu

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuApiModel(
    @SerialName("categories")
    val categories: List<MenuCategoryApiModel>,
)
