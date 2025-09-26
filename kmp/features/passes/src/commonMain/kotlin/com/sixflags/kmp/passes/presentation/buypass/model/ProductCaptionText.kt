package com.sixflags.kmp.passes.presentation.buypass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class PassCaptionText(
    val text: String,
    val style: Style,
)

enum class Style {
    BOLD,
    NORMAL,
}
