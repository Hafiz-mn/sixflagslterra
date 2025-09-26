package com.sixflags.kmp.map.presentation.filters.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param inProgress true when filters are being fetched from the API
 * @param filters list of filters in their accurate checked / unchecked state
 * @param shouldNavigateBackToMap true when the UI needs to navigate back
 */
@ImmutableModel
data class FiltersState internal constructor(
    val inProgress: Boolean,
    val filters: List<FilterUiModel>,
    val shouldNavigateBackToMap: Boolean,
) : ViewState {
    companion object {
        fun initState() = FiltersState(
            inProgress = false,
            filters = emptyList(),
            shouldNavigateBackToMap = false,
        )
    }
}
