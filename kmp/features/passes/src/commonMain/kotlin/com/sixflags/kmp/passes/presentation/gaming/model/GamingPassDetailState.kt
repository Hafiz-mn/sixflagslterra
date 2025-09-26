package com.sixflags.kmp.passes.presentation.gaming.model

import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.core.ui.presentation.gaming.model.GamingInfoUiModel

data class GamingPassDetailState(
    val inProgress: Boolean,
    val passHolderName: String,
    val shouldNavigateBack: Boolean,
    val error: SnackState,
    val reservationInfo: List<GamingInfoUiModel>,
) : ViewState {

    companion object {
        fun initState(): GamingPassDetailState = GamingPassDetailState(
            inProgress = false,
            reservationInfo = emptyList(),
            shouldNavigateBack = false,
            error = SnackState.None,
            passHolderName = "",
        )
    }
}
