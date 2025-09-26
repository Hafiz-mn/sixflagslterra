package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class LocationUiModel(
    val latitude: Double,
    val longitude: Double,
)
