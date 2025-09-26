package com.sixflags.kmp.core.domain.restaurant.model

import com.sixflags.kmp.core.domain.model.Sponsor

data class RestaurantPreview(
    val id: Int,
    val cuisines: List<Cuisine>,
    val isFeatured: Boolean,
    val name: String,
    val thumbnailUrl: String,
    val hasMobileFoodOrdering: Boolean,
    val sponsor: Sponsor?,
)
