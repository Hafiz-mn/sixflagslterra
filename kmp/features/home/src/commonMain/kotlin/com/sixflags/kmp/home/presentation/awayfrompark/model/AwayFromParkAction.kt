package com.sixflags.kmp.home.presentation.awayfrompark.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

@ImmutableModel
sealed class AwayFromParkAction : ViewAction {

    /** Invoked when the user clicks the X on the location permission banner */
    data object DismissLocationBanner : AwayFromParkAction()

    /** Invoked when a user clicks on explore park */
    data class ExplorePark(val parkId: Int) : AwayFromParkAction()

    /** Invoked to refresh the content of the entire screen */
    data object RefreshContent : AwayFromParkAction()

    /** Invoked when a particular components data set should be refreshed */
    data class ReloadContent(val componentId: String) : AwayFromParkAction()

    /** Invoked to refresh the content of the location toast */
    data object RefreshLocationPermissions : AwayFromParkAction()
}
