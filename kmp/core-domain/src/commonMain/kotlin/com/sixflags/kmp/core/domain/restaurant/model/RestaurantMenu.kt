package com.sixflags.kmp.core.domain.restaurant.model

data class RestaurantMenu(
    val restaurant: Restaurant,
    val categories: List<RestaurantMenuCategory>,
)
