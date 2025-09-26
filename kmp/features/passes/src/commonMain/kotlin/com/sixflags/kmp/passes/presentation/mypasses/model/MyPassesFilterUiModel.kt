package com.sixflags.kmp.passes.presentation.mypasses.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class MyPassesFilterUiModel(
    val id: PassFilter,
    val text: String,
    val isSelected: Boolean,
)
