package com.sixflags.kmp.passes.presentation.passbenefits.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class PassBenefitListItem(
    val icon: PassBenefitIcon?,
    val title: String,
    val caption: String?,
    val url: String?,
)
