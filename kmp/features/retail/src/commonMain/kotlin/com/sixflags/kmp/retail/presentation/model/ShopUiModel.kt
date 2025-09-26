package com.sixflags.kmp.retail.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class ShopUiModel(
    val id: Int,
    val name: String,
    val description: String?,
    val isFeatured: Boolean,
    val location: LocationUiModel,
    val thumbnailUrl: String,
    val showWayFindingCTA: Boolean,
    val sponsor: SponsorUiModel?,
)
