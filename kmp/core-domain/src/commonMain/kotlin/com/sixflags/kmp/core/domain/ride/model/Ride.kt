package com.sixflags.kmp.core.domain.ride.model

import com.sixflags.kmp.core.domain.model.Sponsor
import com.sixflags.kmp.core.model.Location

data class Ride(
    val id: Int,
    val name: String,
    val description: String?,
    val type: RideType,
    val parkSection: String?,
    val isFeatured: Boolean,
    val isNew: Boolean,
    val isRegularSeason: Boolean,
    val isFeeRequired: Boolean,
    val isFlashPassEligible: Boolean,
    val flashPassUrl: String?,
    val thumbnailUrl: String, // 1:1 Thumbnail
    val coverImageUrl: String, // 1:1 Thumbnail
    val videoUri: String?,
    val location: Location,
    val waitTime: String?,
    val tagLine: String?,
    val adaGuidelinesUri: String?,
    val rideInfoUri: String?,
    val minimumHeight: Double,
    val minimumHeightDescription: String?,
    val thrillLevel: RideThrillLevel,
    val rideAttributes: RideAttributes,
    val status: RideStatus,
    val sponsor: Sponsor?,
    val isLive: Boolean,
)
