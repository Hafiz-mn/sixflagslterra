package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel
import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel.MAX
import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel.MILD
import com.sixflags.kmp.core.domain.ride.model.RideThrillLevel.MODERATE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_THRILLLEVEL_MAX_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_THRILLLEVEL_MILD_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_THRILLLEVEL_MODERATE_LABEL
import com.sixflags.kmp.core.utils.StringResolver

fun RideThrillLevel.labelText(stringResolver: StringResolver): String {
    return when (this) {
        MAX -> stringResolver.resolve(RIDE_THRILLLEVEL_MAX_LABEL)
        MODERATE -> stringResolver.resolve(RIDE_THRILLLEVEL_MODERATE_LABEL)
        MILD -> stringResolver.resolve(RIDE_THRILLLEVEL_MILD_LABEL)
    }
}
