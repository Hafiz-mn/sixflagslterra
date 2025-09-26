package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class PassHolderUiModel(
    val id: String,
    val label: String,
    val creditIds: List<String>,
    val isSelected: Boolean,
)
