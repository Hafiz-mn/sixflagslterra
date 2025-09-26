package com.sixflags.kmp.core.domain.restaurant.model

sealed class RestaurantMenuItem(open val name: String) {

    data class SimpleMenuItem(
        override val name: String,
    ) : RestaurantMenuItem(name)

    data class RichMenuItem(
        val id: String,
        override val name: String,
        val description: String,
        val calories: String,
        val imageUrl: String,
        val baseCost: Double,
        val flavors: List<RestaurantMenuItemOption>,
        val extras: List<RestaurantMenuItemOption>,
        val ingredients: List<RestaurantMenuItemOption>,
        val diningPlanType: DiningPlanType,
        val allergens: String?,
        val combos: List<MenuItemComboGroup>,
    ) : RestaurantMenuItem(name)
}
