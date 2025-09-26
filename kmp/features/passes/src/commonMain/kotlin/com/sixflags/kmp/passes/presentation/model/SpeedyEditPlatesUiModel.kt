package com.sixflags.kmp.passes.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel

@ImmutableModel
data class SpeedyEditPlatesUiModel(
    val seasonPasses: List<SpeedyPassUiModel>,
    val parkSeasonUrl: String,
    val parkDailyUrl: String,
    val hasSpeedyLogoAccess: Boolean,
)
