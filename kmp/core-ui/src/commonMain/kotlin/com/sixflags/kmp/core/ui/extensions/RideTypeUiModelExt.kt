package com.sixflags.kmp.core.ui.extensions

import com.sixflags.kmp.core.domain.ride.model.RideType
import com.sixflags.kmp.core.ui.model.RideTypeUiModel

fun RideTypeUiModel.toRideType(): RideType {
    return when (this) {
        RideTypeUiModel.THRILL -> RideType.THRILL
        RideTypeUiModel.FAMILY -> RideType.FAMILY
        RideTypeUiModel.KIDS -> RideType.KIDS
        RideTypeUiModel.FRIGHT_FEST -> RideType.FRIGHT_FEST
        RideTypeUiModel.WATER -> RideType.WATER
        RideTypeUiModel.MAZE -> RideType.MAZE
        RideTypeUiModel.SCARY -> RideType.SCARY
        RideTypeUiModel.HIP -> RideType.HIP
        RideTypeUiModel.HOLIDAY_ATTRACTION -> RideType.HOLIDAY_ATTRACTION
        RideTypeUiModel.UNKNOWN -> RideType.UNKNOWN
    }
}
