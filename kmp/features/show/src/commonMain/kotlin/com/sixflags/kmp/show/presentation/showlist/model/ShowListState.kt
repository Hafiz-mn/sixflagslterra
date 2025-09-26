package com.sixflags.kmp.show.presentation.showlist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.show.presentation.model.ShowTypeUiModel
import com.sixflags.kmp.show.presentation.model.ShowUiModel

/**
 * @param inProgress true when data is being loaded
 * @param titleText title text for the screen
 * @param shows list of [ShowUiModel]s
 * @param errorMessage text to show in case an error occurs
 */
@ImmutableModel
data class ShowListState internal constructor(
    val inProgress: Boolean,
    val titleText: String,
    val shows: List<ShowUiModel>,
    val showTypeFilters: List<ShowTypeFilterUiModel>,
    val errorMessage: String?,
) : ViewState {
    val selectedShowType: ShowTypeUiModel? = showTypeFilters
        .firstOrNull { it.isSelected }
        ?.type

    companion object {
        fun initState() = ShowListState(
            inProgress = false,
            titleText = "",
            shows = emptyList(),
            showTypeFilters = emptyList(),
            errorMessage = null,
        )
    }
}
