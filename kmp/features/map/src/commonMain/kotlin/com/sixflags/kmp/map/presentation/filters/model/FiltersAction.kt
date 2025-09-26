package com.sixflags.kmp.map.presentation.filters.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class FiltersAction : ViewAction {

    /** Invoked when a filter's (parent or child) checked state needs to be toggled */
    data class ToggleFilter(val filterId: Int) : FiltersAction()

    /* Invoked when the current checked/unchecked state of filters needs to be applied */
    data object ApplyFilters : FiltersAction()
}
