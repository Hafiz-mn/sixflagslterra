package com.sixflags.kmp.core.domain.restaurant.model

data class RestaurantMenuCategory(
    val id: String,
    val name: String,
    val menuItems: List<RestaurantMenuItem>,
)
