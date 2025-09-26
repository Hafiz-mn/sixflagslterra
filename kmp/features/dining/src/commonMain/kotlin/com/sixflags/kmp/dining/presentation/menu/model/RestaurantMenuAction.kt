package com.sixflags.kmp.dining.presentation.menu.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class RestaurantMenuAction : ViewAction {

    data class ToggleSearch(val shouldClearSearchText: Boolean = true) : RestaurantMenuAction()

    data class SearchMenu(val searchQuery: String) : RestaurantMenuAction()

    data class SelectCategory(val id: String) : RestaurantMenuAction()

    /** Invoked when the user presses the back arrow to navigate back to the previous screen */
    data object NavigateBack : RestaurantMenuAction()

    data object Retry : RestaurantMenuAction()

    data object DismissLocationNotice : RestaurantMenuAction()

    data object Refresh : RestaurantMenuAction()
}
