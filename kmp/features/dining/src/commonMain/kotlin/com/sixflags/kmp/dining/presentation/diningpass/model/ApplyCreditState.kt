package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class ApplyCreditState(
    val enableDoneCTA: Boolean,
    val passHolders: List<PassHolderUiModel>,
) : ViewState {
    companion object {
        fun initState() = ApplyCreditState(
            enableDoneCTA = false,
            passHolders = emptyList(),
        )
    }
}
