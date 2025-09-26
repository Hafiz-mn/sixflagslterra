package com.sixflags.kmp.passes.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class TicketUiModel(
    val id: Long,
    val ownerName: String,
    val time: String,
    val station: String,
)
