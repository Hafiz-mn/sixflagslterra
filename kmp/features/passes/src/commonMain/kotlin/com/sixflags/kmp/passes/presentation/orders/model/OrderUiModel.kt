package com.sixflags.kmp.passes.presentation.orders.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class OrderUiModel(
    val date: String,
    val number: String,
)
