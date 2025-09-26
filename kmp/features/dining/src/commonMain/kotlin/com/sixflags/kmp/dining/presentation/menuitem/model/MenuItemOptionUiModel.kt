package com.sixflags.kmp.dining.presentation.menuitem.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
sealed class MenuItemOptionUiModel(
    open val id: String,
    open val title: String,
) {
    @ImmutableModel
    data class Header(
        override val id: String,
        override val title: String,
        val showRequiredPill: Boolean,
    ) : MenuItemOptionUiModel(id, title)

    @ImmutableModel
    data class SingleSelectOption(
        override val id: String,
        override val title: String,
        val categoryId: String,
        val imageUrl: String,
        val calories: String,
        val price: String,
        val isSelected: Boolean,
    ) : MenuItemOptionUiModel(id, title)

    @ImmutableModel
    data class MultiSelectOption(
        override val id: String,
        override val title: String,
        val calories: String,
        val price: String,
        val isSelected: Boolean,
    ) : MenuItemOptionUiModel(id, title)
}
