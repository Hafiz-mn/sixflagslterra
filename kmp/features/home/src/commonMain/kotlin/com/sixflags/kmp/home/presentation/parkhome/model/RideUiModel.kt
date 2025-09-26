package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class RideUiModel constructor(
    val rideId: Int,
    val name: String,
    val isFlashPassEligible: Boolean,
    val showDirectionsCta: Boolean,
    val rideTypeText: String,
    val imageUrl: String,
    val captionText: String?,
    val location: LocationUiModel,
    val sponsor: SponsorUiModel?,
    val isLive: Boolean,
)
