package com.sixflags.kmp.home.presentation.selectpark.list.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class SelectParkListAction : ViewAction {

    /** Invoked when user clicks on search input or cancel search button */
    data class ToggleSearch(val shouldClearSearchText: Boolean = true) : SelectParkListAction()

    /** Invoked when the user enters search text into the search field */
    data class UpdateSearchTextFilterParks(val searchQuery: String) : SelectParkListAction()

    /** Invoked when a park is selected */
    data class ExplorePark(val parkId: Int) : SelectParkListAction()
}
