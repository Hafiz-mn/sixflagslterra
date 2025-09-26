package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class RestaurantOptionFilterUiModel(
    val type: RestaurantOptionFilter,
    val labelText: String,
    val isEnabled: Boolean,
)
