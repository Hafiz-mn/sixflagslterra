package com.sixflags.kmp.gaming.presentation.schedule.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
data class TimeSlotUiModel(
    val id: Int,
    val startTime: String,
    val title: String,
    val subtitle: String,
    val hasSlots: Boolean,
    val isSelected: Boolean,
)
