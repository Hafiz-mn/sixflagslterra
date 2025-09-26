package com.sixflags.kmp.core.ui.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class SponsorUiModel(
    val caption: String,
    val logoUrl: String,
)
