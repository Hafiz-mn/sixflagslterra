package com.sixflags.kmp.dining.presentation.orders.list.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class FoodOrderUiModel(
    val id: String,
    val restaurantName: String,
    val thumbnailUrl: String,
    val caption: String,
)
