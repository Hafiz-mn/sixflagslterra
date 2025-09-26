package com.sixflags.kmp.dining.presentation.orders.list.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class FoodOrderListState(
    val inProgress: Boolean,
    val items: List<FoodOrderUiModel>,
) : ViewState {
    companion object {
        fun initState() = FoodOrderListState(
            inProgress = false,
            items = emptyList(),
        )
    }
}
