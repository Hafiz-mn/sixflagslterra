package com.sixflags.kmp.passes.presentation.buypass.list.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.passes.presentation.buypass.model.PassProductUiModel

@ImmutableModel
data class BuyPassState(
    val inProgress: Boolean,
    val error: String?,
    val passes: List<PassProductUiModel>,
    val memberships: List<PassProductUiModel>,
    val parkName: String,
) : ViewState {
    companion object {
        fun initState() = BuyPassState(
            inProgress = false,
            error = null,
            parkName = "",
            passes = emptyList(),
            memberships = emptyList(),
        )
    }
}
