package com.sixflags.kmp.show.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class ShowUiModel(
    val id: Int,
    val name: String,
    val thumbnailUrl: String,
    val locationInPark: String?,
    val startTimes: List<String>,
    val type: ShowTypeUiModel,
    val isUpcoming: Boolean,
    val sponsor: SponsorUiModel?,
)
