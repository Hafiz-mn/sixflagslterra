package com.sixflags.android.ride.extensions

import com.sixflags.android.core.ui.R
import com.sixflags.kmp.core.ui.model.RideTypeUiModel

internal fun RideTypeUiModel.getIconRes() = when (this) {
    RideTypeUiModel.THRILL -> R.drawable.ic_ride_type_thrill
    RideTypeUiModel.FAMILY -> R.drawable.ic_ride_type_family
    RideTypeUiModel.KIDS -> R.drawable.ic_ride_type_kids
    else -> R.drawable.ic_ride_type_kids
}

internal fun RideTypeUiModel.getAnimRes() = when (this) {
    RideTypeUiModel.THRILL -> R.raw.lottie_ride_thrill
    RideTypeUiModel.FAMILY -> R.raw.lottie_ride_family
    RideTypeUiModel.KIDS -> R.raw.lottie_ride_kids
    else -> R.raw.lottie_ride_family
}
