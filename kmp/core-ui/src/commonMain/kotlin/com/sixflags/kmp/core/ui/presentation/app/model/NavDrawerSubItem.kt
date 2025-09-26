package com.sixflags.kmp.core.ui.presentation.app.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
sealed class NavDrawerSubItem {

    @ImmutableModel
    data class Park(
        val parkId: Int,
        var parkName: String = "",
        val captionText: String,
    ) : NavDrawerSubItem()

    @ImmutableModel
    data class Action(val text: String) : NavDrawerSubItem()

    @ImmutableModel
    data class Empty(val text: String) : NavDrawerSubItem()
}
