package com.sixflags.kmp.core.ui.model.event

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SponsorUiModel

@ImmutableModel
data class EventUiModel(
    val id: Int,
    val name: String,
    val thumbnailUrl: String,
    val date: String,
    val url: String?,
    // TODO: Remove and use sponsor field
    val eventSponsor: EventSponsorUiModel? = null,
    val isGamingHouse: Boolean,
    val sponsor: SponsorUiModel?,
)
