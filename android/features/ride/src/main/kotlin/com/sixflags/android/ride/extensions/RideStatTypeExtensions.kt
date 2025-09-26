package com.sixflags.android.ride.extensions

import com.sixflags.android.core.ui.R
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideStatType
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_DURATION
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_ELEVATION
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_LENGTH
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_SPEED
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_THRILL_LEVEL

internal fun RideStatType.getIconRes() = when (this) {
    RideStatType.ELEVATION -> R.drawable.ic_ride_stat_elevation
    RideStatType.LENGTH -> R.drawable.ic_ride_stat_length
    RideStatType.DURATION -> R.drawable.ic_ride_stat_duration
    else -> R.drawable.ic_ride_stat_default
}

internal fun RideStatType.getTag() = when (this) {
    RideStatType.THRILL_LEVEL -> RIDE_THRILL_LEVEL
    RideStatType.DURATION -> RIDE_DURATION
    RideStatType.TOP_SPEED -> RIDE_SPEED
    RideStatType.LENGTH -> RIDE_LENGTH
    RideStatType.ELEVATION -> RIDE_ELEVATION
    else -> null
}
