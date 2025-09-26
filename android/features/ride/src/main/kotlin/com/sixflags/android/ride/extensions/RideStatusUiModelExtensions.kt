package com.sixflags.android.ride.extensions

import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.theme.PastelBlue
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.PastelNavy
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.TextColorCouponDining
import com.sixflags.android.ride.R
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.CLOSED
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.CLOSED_FOR_SEASON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.TEMPORARILY_CLOSED
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.TEMPORARILY_CLOSED_DUE_TO_WEATHER

internal fun RideStatusUiModel.toBackgroundColor(): Color {
    return when (this) {
        CLOSED -> PastelNavy
        TEMPORARILY_CLOSED -> PastelNavy
        CLOSED_FOR_SEASON -> PastelNavy
        TEMPORARILY_CLOSED_DUE_TO_WEATHER -> PastelNavy
        COMING_SOON -> PastelGreen
        else -> PastelBlue
    }
}

internal fun RideStatusUiModel.toIconRes(): Int {
    return when (this) {
        CLOSED -> R.drawable.ic_ride_closed
        TEMPORARILY_CLOSED -> R.drawable.ic_ride_closed
        CLOSED_FOR_SEASON -> R.drawable.ic_ride_closed
        TEMPORARILY_CLOSED_DUE_TO_WEATHER -> R.drawable.ic_ride_closed_due_to_weather
        COMING_SOON -> R.drawable.ic_sparkle
        else -> R.drawable.ic_sparkle
    }
}

internal fun RideStatusUiModel.toIconTint(): Color {
    return when (this) {
        COMING_SOON -> TextColorCouponDining
        else -> PrimaryNavyBlue
    }
}

internal fun RideStatusUiModel.toStringRes(): Int {
    return when (this) {
        CLOSED -> R.string.Rides_StatusClosed_Label
        TEMPORARILY_CLOSED -> R.string.Rides_StatusTemporarilyClosed_Label
        CLOSED_FOR_SEASON -> R.string.Rides_StatusClosedForSeason_Label
        TEMPORARILY_CLOSED_DUE_TO_WEATHER -> R.string.Rides_StatusClosedDueToWeather_Label
        COMING_SOON -> R.string.Rides_StatusComingSoon_Label
        else -> R.string.Rides_StatusComingSoon_Label
    }
}

internal fun RideStatusUiModel.toTextColor(): Color {
    return when (this) {
        COMING_SOON -> TextColorCouponDining
        else -> PrimaryNavyBlue
    }
}
