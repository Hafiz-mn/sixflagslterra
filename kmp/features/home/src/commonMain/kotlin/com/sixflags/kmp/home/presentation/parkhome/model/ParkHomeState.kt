package com.sixflags.kmp.home.presentation.parkhome.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.SpeedyPassUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks

/**
 * @param parkName name of the Park
 * @param isOpen true if park is open according to its hours (note: this does not account for timezones at the moment)
 * @param parkHoursText text containing a park's open hours
 * @param showUploadPassCta true is user has no passes added
 * @param contentItems list of `HomeContent`s to display on the screen
 * @param shouldNavigateToWayFinding is set to true after the `InitiateWayFinding` view action is dispatched
 * @param errorMessage optional error message that could be thrown if things go wrong
 */
@ImmutableModel
data class ParkHomeState(
    val parkId: Int,
    val parkName: String,
    val isOpen: Boolean,
    val parkHoursText: String,
    val showUploadPassCta: Boolean,
    val contentItems: List<ParkHomeContent>,
    val shouldNavigateToWayFinding: Boolean,
    val errorMessage: String?,
    val accessibilityLinks: AccessibilityLinks,
    val parkHoursUrl: String?,
    val parkBlackFridayUrl: String?,
    val chatUrl: String,
    val speedyDailyStoreUrl: String?,
    val speedySeasonStoreUrl: String?,
    val hasSpeedyLogoAccess: Boolean,
    val showMobileFoodOrderingBanner: Boolean,
    val showBlackFridayBanner: Boolean,
    val displaySpeedySheet: Boolean,
    val listFolios: List<SpeedyPassUiModel>,
    val dialogState: DialogState,
    val showPromotionBanner: Boolean,
) : ViewState {
    companion object {
        fun initState() = ParkHomeState(
            parkId = 0,
            parkName = "",
            isOpen = false,
            parkHoursText = "",
            showUploadPassCta = false,
            contentItems = emptyList(),
            shouldNavigateToWayFinding = false,
            errorMessage = null,
            accessibilityLinks = AccessibilityLinks(null, emptyList()),
            parkHoursUrl = null,
            parkBlackFridayUrl = null,
            chatUrl = "",
            showMobileFoodOrderingBanner = false,
            showBlackFridayBanner = false,
            displaySpeedySheet = false,
            listFolios = emptyList(),
            hasSpeedyLogoAccess = false,
            speedyDailyStoreUrl = null,
            speedySeasonStoreUrl = null,
            dialogState = DialogState.None,
            showPromotionBanner = false,
        )
    }
}
