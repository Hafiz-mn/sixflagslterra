package com.sixflags.kmp.dining.presentation.orders.detail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class FoodOrderItemUiModel(
    val title: String,
    val captions: List<String>,
    val price: String,
)
