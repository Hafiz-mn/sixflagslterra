package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class ShopUiModel(
    val id: Int,
    val name: String,
    val thumbnailUrl: String,
    val showDirectionsCta: Boolean,
    val location: LocationUiModel,
    val sponsor: SponsorUiModel?,
)
