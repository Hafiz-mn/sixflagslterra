package com.sixflags.kmp.dining.data.model.menu

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuItemOptionApiModel(
    @SerialName("uuid")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String,
    @SerialName("calories")
    val calories: String,
    @SerialName("modifierType")
    val modifierType: String,
    @SerialName("priceInCents")
    val price: Long,
)
