package com.sixflags.kmp.core.domain.restaurant.model

import com.sixflags.kmp.core.domain.model.ModifierType

data class RestaurantMenuItemOption(
    val id: String,
    val name: String,
    val imageUrl: String,
    val calories: String,
    val additionalCost: Double,
    val modifierType: ModifierType,
)
