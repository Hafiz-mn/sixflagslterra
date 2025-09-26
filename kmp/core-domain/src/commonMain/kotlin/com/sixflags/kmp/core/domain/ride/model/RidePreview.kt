package com.sixflags.kmp.core.domain.ride.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class RidePreview(
    val id: Int,
    val type: RideType,
    val isFeatured: Boolean,
    val name: String,
    val isFlashPassEligible: Boolean,
    val imageUrl: String, // 16:9 Image
    val thumbnailUrl: String, // 1:1 Thumbnail
    val location: Location,
    val waitTime: String?,
    val status: RideStatus,
    val sponsor: Sponsor?,
    val isSensource: Boolean,
)
