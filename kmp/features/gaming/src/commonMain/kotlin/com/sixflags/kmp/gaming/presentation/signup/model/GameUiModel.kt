package com.sixflags.kmp.gaming.presentation.signup.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class GameUiModel(
    val type: GameTypeUiModel,
    val name: String,
    val station: String,
    val minAge: Int,
    val isSelected: Boolean,
)
