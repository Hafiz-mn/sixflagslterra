@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.dining.presentation.menu.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

sealed class MenuUiModel(open val title: String) {
    @ImmutableModel
    data class HeaderUiModel(
        override val title: String,
        val categoryId: String,
    ) : MenuUiModel(title)

    @ImmutableModel
    sealed class MenuItemUiModel(override val title: String) : MenuUiModel(title) {
        @ImmutableModel
        data class SimpleItemUiModel(override val title: String) : MenuItemUiModel(title)

        @ImmutableModel
        data class RichItemUiModel(
            val id: String,
            override val title: String,
            val thumbnailUrl: String,
            val calorieText: String,
            val priceText: String,
            val diningPlanText: String?,
        ) : MenuItemUiModel(title)
    }
}
