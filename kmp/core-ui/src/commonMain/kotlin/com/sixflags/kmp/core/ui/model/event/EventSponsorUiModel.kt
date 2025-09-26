package com.sixflags.kmp.core.ui.model.event

import com.sixflags.kmp.core.ui.core.ImmutableModel

// TODO() Remove this UiModel and use generic SponsorUiModel for all the screens
@ImmutableModel
data class EventSponsorUiModel(
    val caption: String,
    val logoUrl: String,
)
