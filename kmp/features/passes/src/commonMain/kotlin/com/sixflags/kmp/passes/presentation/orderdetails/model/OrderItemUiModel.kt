package com.sixflags.kmp.passes.presentation.orderdetails.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class OrderItemUiModel(
    val folioId: String,
    val name: String,
    val homeParkId: Int,
    val parkName: String,
    val isAlreadyAdded: Boolean,
)
