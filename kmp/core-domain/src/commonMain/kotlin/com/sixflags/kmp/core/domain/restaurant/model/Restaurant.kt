package com.sixflags.kmp.core.domain.restaurant.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class Restaurant(
    val id: Int,
    val cuisines: List<Cuisine>,
    val isFeatured: Boolean,
    val name: String,
    val thumbnailUrl: String, // 1:1 Image URL
    val imageUrl: String, // 16:9 Image URL
    val hasMobileFoodOrdering: Boolean,
    val acceptsDiningPass: Boolean,
    val description: String?,
    val location: Location,
    val sponsor: Sponsor?,
)
