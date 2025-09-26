package com.sixflags.kmp.map.presentation.map.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel

@ImmutableModel
sealed class MapLocationUiModel(
    open val id: Int,
    open val imageUrl: String,
    open val titleText: String,
    open val entrance: LocationUiModel,
) {
    @ImmutableModel
    data class SimpleMapLocationUiModel(
        override val id: Int,
        override val imageUrl: String,
        override val titleText: String,
        override val entrance: LocationUiModel,
    ) : MapLocationUiModel(id, imageUrl, titleText, entrance)

    @ImmutableModel
    data class RichMapLocationUiModel(
        override val id: Int,
        override val imageUrl: String,
        override val titleText: String,
        override val entrance: LocationUiModel,
        val type: MapLocationTypeUiModel,
        val captionText: String,
        val subtitleText: String,
        val url: String? = null,
    ) : MapLocationUiModel(id, imageUrl, titleText, entrance)
}
