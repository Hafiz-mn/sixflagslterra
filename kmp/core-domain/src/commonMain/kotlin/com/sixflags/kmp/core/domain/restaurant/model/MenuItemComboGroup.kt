package com.sixflags.kmp.core.domain.restaurant.model

data class MenuItemComboGroup(
    // The title also serves as an ID for the combo group, given that the API does not provide an identifier
    val title: String,
    val options: List<RestaurantMenuItemOption>,
)
