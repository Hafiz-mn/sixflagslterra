package com.sixflags.kmp.core.domain.retail.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class ShopPreview(
    val id: Int,
    val name: String,
    val isFeatured: Boolean,
    val imageUrl: String, // 16:9 Image URL
    val location: Location,
    val sponsor: Sponsor?,
)
