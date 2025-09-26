package com.sixflags.kmp.passes.presentation.coupons.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel

@ImmutableModel
data class CouponDetailState internal constructor(
    val inProgress: Boolean,
    val type: CouponTypeUiModel,
    val pillText: String,
    val headerText: String,
    val captionText: String,
    val titleText: String,
    val bodyText: String,
    val mediaNumber: String,
) : ViewState {
    companion object {
        fun initState() = CouponDetailState(
            inProgress = false,
            type = CouponTypeUiModel.OTHER,
            pillText = "",
            headerText = "",
            captionText = "",
            titleText = "",
            bodyText = "",
            mediaNumber = "",
        )
    }
}
