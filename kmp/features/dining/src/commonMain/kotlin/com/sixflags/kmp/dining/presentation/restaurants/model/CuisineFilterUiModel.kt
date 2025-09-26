package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class CuisineFilterUiModel(
    val cuisine: CuisineUiModel,
    val text: String,
    val isSelected: Boolean,
)
