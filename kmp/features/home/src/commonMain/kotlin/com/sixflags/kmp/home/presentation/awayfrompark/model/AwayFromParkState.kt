package com.sixflags.kmp.home.presentation.awayfrompark.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks

/**
 * @param showUploadPassCta true is user has no passes added
 * @param showViewPassesCta true is user passes added
 * @param contentItems list of `AwayFromParkContent`s to display on the screen
 * @param errorMessage optional error message that could be thrown if things go wrong
 */
@ImmutableModel
data class AwayFromParkState(
    val showViewPassesCta: Boolean,
    val showUploadPassCta: Boolean,
    val showEnableLocation: Boolean,
    val contentItems: List<AwayFromParkContent>,
    val errorMessage: String?,
    val accessibilityLinks: AccessibilityLinks,
    val safariAdventureUrl: String,
) : ViewState {
    companion object {
        fun initState() = AwayFromParkState(
            showViewPassesCta = false,
            showUploadPassCta = false,
            showEnableLocation = false,
            contentItems = emptyList(),
            errorMessage = null,
            accessibilityLinks = AccessibilityLinks(null, emptyList()),
            safariAdventureUrl = "",
        )
    }
}
