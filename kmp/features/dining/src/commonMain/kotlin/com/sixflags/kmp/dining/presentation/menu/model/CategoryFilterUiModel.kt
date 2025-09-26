package com.sixflags.kmp.dining.presentation.menu.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class CategoryFilterUiModel(
    val categoryId: String,
    val title: String,
    val isSelected: Boolean,
)
