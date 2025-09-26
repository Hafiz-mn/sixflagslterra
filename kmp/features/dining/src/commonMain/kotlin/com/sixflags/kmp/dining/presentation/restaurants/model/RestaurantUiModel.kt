package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class RestaurantUiModel(
    val restaurantId: Int,
    val cuisines: List<CuisineUiModel>,
    val name: String,
    val description: String,
    val hasMobileFoodOrdering: Boolean,
    val acceptsDiningPass: Boolean,
    val isOpen: Boolean,
    val imageUrl: String,
    val cuisineLabelText: String,
    val showWayFindingCTA: Boolean,
    val location: LocationUiModel,
    val sponsor: SponsorUiModel?,
)
