package com.sixflags.kmp.ride.presentation.ridelist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.RideTypeUiModel

@ImmutableModel
data class RideTypeFilterUiModel(
    val type: RideTypeUiModel,
    val label: String,
    val isSelected: Boolean,
)
