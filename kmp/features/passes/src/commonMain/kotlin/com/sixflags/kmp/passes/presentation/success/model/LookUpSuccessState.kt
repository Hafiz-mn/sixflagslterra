package com.sixflags.kmp.passes.presentation.success.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param titleText title for display
 * @param subtitleText subtitle for display
 */
@ImmutableModel
data class LookUpSuccessState internal constructor(
    val titleText: String,
    val subtitleText: String,
) : ViewState {
    companion object {
        fun initState() = LookUpSuccessState(
            titleText = "",
            subtitleText = "",
        )
    }
}
