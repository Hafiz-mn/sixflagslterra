package com.sixflags.kmp.show.presentation.showlist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel

@ImmutableModel
data class ShowTypeFilterUiModel(
    val type: ShowTypeUiModel?,
    val label: String,
    val isSelected: Boolean,
)
