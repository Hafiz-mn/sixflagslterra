package com.sixflags.kmp.map.presentation.filters.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class FilterUiModel(
    val id: Int,
    val name: String,
    val children: List<FilterUiModel>,
    val isSelected: SelectedState,
)
