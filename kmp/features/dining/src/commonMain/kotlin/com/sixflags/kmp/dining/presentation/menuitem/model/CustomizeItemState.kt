package com.sixflags.kmp.dining.presentation.menuitem.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class CustomizeItemState(
    val items: List<MenuItemOptionUiModel.MultiSelectOption>,
) : ViewState {
    companion object {
        fun initState() = CustomizeItemState(emptyList())
    }
}
