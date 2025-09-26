package com.sixflags.kmp.ride.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RideTypeUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel

@ImmutableModel
data class RideUiModel(
    val id: Int,
    val name: String,
    val waitTime: String?,
    val thumbnailUrl: String,
    val isFeatured: Boolean,
    val isFlashPassEligible: Boolean,
    val type: RideTypeUiModel,
    val status: RideStatusUiModel,
    val sponsor: SponsorUiModel?,
    val isLive: Boolean,
)
