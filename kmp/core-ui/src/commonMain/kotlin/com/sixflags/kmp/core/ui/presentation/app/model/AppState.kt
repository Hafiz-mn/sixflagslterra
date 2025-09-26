package com.sixflags.kmp.core.ui.presentation.app.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class AppState(
    val drawerItems: List<NavDrawerUiModel>,
    val errorMessage: String?,
    val privacyPolicyUrl: String,
    val termsOfUsePolicyUrl: String,
    val feedbackUrl: String,
) : ViewState {
    companion object {
        fun initState() = AppState(
            drawerItems = emptyList(),
            errorMessage = null,
            privacyPolicyUrl = "",
            termsOfUsePolicyUrl = "",
            feedbackUrl = "",
        )
    }
}
