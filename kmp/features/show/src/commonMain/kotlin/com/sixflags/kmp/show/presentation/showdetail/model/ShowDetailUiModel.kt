package com.sixflags.kmp.show.presentation.showdetail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class ShowDetailUiModel(
    val name: String,
    val imageUrl: String,
    val date: String?,
    val type: String,
    val locationInPark: String?,
    val location: LocationUiModel?,
    val description: String?,
    val sponsor: SponsorUiModel?,
    val id: Int,
)
