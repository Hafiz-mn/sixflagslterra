package com.sixflags.kmp.core.domain.retail.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class Shop(
    val id: Int,
    val name: String,
    val description: String?,
    val isFeatured: Boolean,
    val location: Location,
    val imageUrl: String, // 16:9 Image URL
    val thumbnailUrl: String, // 1:1 Image URL\
    val sponsor: Sponsor?,
)
