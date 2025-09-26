package com.sixflags.kmp.passes.presentation.passbenefits.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel

@ImmutableModel
data class CouponCategoryUiModel(
    val type: CouponTypeUiModel,
    val title: String,
    val caption: String,
)
