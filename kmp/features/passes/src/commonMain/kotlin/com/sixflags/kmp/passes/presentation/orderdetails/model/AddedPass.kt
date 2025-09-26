package com.sixflags.kmp.passes.presentation.orderdetails.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class AddedPass(
    val title: String,
    val parkId: Int,
)
