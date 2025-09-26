package com.sixflags.kmp.passes.presentation.mypasses.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
enum class PassFilter {
    ALL,
    SEASON,
    EVENT,
    DAY,
}
