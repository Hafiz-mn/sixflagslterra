package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.domain.ride.model.RideType.FAMILY
import com.sixflags.kmp.core.domain.ride.model.RideType.FRIGHT_FEST
import com.sixflags.kmp.core.domain.ride.model.RideType.HIP
import com.sixflags.kmp.core.domain.ride.model.RideType.HOLIDAY_ATTRACTION
import com.sixflags.kmp.core.domain.ride.model.RideType.KIDS
import com.sixflags.kmp.core.domain.ride.model.RideType.MAZE
import com.sixflags.kmp.core.domain.ride.model.RideType.SCARY
import com.sixflags.kmp.core.domain.ride.model.RideType.THRILL
import com.sixflags.kmp.core.domain.ride.model.RideType.UNKNOWN
import com.sixflags.kmp.core.domain.ride.model.RideType.WATER
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_FAMILYRIDE_FILTER_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_FAMILYRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_FRIGHTFESTRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_HIPRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_HOLIDAYATTRACTIONRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_KIDSRIDE_FILTER_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_KIDSRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_MAZERIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_SCARYRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_THRILLRIDE_FILTER_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_THRILLRIDE_LABEL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RIDE_WATERRIDE_LABEL
import com.sixflags.kmp.core.utils.StringResolver

fun RideType.labelText(stringResolver: StringResolver): String {
    return when (this) {
        THRILL -> stringResolver.resolve(RIDE_THRILLRIDE_LABEL)
        FAMILY -> stringResolver.resolve(RIDE_FAMILYRIDE_LABEL)
        KIDS -> stringResolver.resolve(RIDE_KIDSRIDE_LABEL)
        FRIGHT_FEST -> stringResolver.resolve(RIDE_FRIGHTFESTRIDE_LABEL)
        WATER -> stringResolver.resolve(RIDE_WATERRIDE_LABEL)
        MAZE -> stringResolver.resolve(RIDE_MAZERIDE_LABEL)
        SCARY -> stringResolver.resolve(RIDE_SCARYRIDE_LABEL)
        HIP -> stringResolver.resolve(RIDE_HIPRIDE_LABEL)
        HOLIDAY_ATTRACTION -> stringResolver.resolve(RIDE_HOLIDAYATTRACTIONRIDE_LABEL)
        UNKNOWN -> ""
    }
}

fun RideType.filterLabelText(stringResolver: StringResolver): String {
    return when (this) {
        THRILL -> stringResolver.resolve(RIDE_THRILLRIDE_FILTER_LABEL)
        FAMILY -> stringResolver.resolve(RIDE_FAMILYRIDE_FILTER_LABEL)
        KIDS -> stringResolver.resolve(RIDE_KIDSRIDE_FILTER_LABEL)
        else -> ""
    }
}
