package com.sixflags.kmp.passes.presentation.buypass.detail.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.passes.presentation.buypass.model.PassProductUiModel

/**
 * @param passes list of available pass products
 * @param groupPassOptions list of options for a group pass to be shown ONLY for a group pass product
 * @param initIndex initial index for pass products carousel
 */
@ImmutableModel
data class BuyPassDetailState(
    val passes: List<PassProductUiModel>,
    val groupPassOptions: List<GroupPassOptionUiModel>,
    val initIndex: Int,
) : ViewState {
    companion object {
        fun initState() = BuyPassDetailState(
            passes = emptyList(),
            groupPassOptions = emptyList(),
            initIndex = 0,
        )
    }
}
