package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCName

@OptIn(ExperimentalObjCName::class)
@ObjCName(name = "FeaturedRestaurantUiModel")
@ImmutableModel
data class RestaurantUiModel(
    val restaurantId: Int,
    val name: String,
    val imageUrl: String,
    val cuisineTypeText: String,
    val hasMobileFoodOrdering: Boolean,
    val sponsor: SponsorUiModel?,
)
