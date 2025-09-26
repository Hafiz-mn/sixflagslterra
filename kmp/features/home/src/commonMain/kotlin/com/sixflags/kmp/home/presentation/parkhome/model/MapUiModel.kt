package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class MapUiModel internal constructor(
    val type: MapTypeUiModel,
    val thumbnailUrl: String,
)
