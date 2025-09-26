package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class ShowUiModel(
    val id: Int,
    val name: String,
    val locationInPark: String?,
    val thumbnailUrl: String,
    val startTimes: List<String>,
    val sponsor: SponsorUiModel?,
)
