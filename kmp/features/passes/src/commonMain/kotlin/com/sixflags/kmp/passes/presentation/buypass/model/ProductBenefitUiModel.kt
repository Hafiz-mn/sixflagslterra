package com.sixflags.kmp.passes.presentation.buypass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class ProductBenefitUiModel(
    val text: String,
    val isIncluded: Boolean,
)
