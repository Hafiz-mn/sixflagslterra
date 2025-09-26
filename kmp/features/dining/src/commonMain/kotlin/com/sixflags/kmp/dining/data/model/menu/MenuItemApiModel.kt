package com.sixflags.kmp.dining.data.model.menu

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuItemApiModel(
    @SerialName("uuid")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("description")
    val description: String?,
    @SerialName("allergens")
    val allergens: String?,
    @SerialName("thumbnailUri")
    val thumbnailUrl: String,
    @SerialName("priceInCents")
    val price: Long,
    @SerialName("calories")
    val calories: String,
    @SerialName("asdpType")
    val asdpType: String,
    @SerialName("flavors")
    val flavors: List<MenuItemOptionApiModel>,
    @SerialName("extras")
    val extras: List<MenuItemOptionApiModel>,
    @SerialName("ingredients")
    val ingredients: List<MenuItemOptionApiModel>,
    @SerialName("combos")
    val combos: Map<String, List<MenuItemOptionApiModel>>,
)
