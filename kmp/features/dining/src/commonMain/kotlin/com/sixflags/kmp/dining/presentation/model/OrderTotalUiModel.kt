package com.sixflags.kmp.dining.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class OrderTotalUiModel(
    val inProgress: Boolean,
    val error: String?,
    val lines: List<OrderTotalLineUiModel>,
    val grandTotalText: String,
) {
    companion object {
        fun initState() = OrderTotalUiModel(
            inProgress = true, // We always want the initial state of this ui model to be loading
            error = null,
            lines = emptyList(),
            grandTotalText = "",
        )
    }
}
