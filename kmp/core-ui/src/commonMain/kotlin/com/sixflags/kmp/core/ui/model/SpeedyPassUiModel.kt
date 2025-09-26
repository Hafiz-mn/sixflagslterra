package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class SpeedyPassUiModel(
    val folioId: String,
    val ownerName: String,
    val passName: String,
    val mediaNumber: String,
    val passColor: PassColorUiModel,
    val hasSpeedy: Boolean,
)
