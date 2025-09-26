package com.sixflags.kmp.gaming.presentation.confirmation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.core.ui.presentation.gaming.model.GamingInfoUiModel

@ImmutableModel
data class GamingConfirmationState internal constructor(
    val inProgress: Boolean,
    val reservationInfo: List<GamingInfoUiModel>,
    val reservationId: Long,
) : ViewState {

    companion object {
        fun initState() = GamingConfirmationState(
            inProgress = false,
            reservationInfo = emptyList(),
            reservationId = 0L,
        )
    }
}
