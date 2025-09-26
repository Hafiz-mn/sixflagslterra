package com.sixflags.kmp.retail.presentation.shoplist.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.retail.Constants.MERCH_STORE_URL
import com.sixflags.kmp.retail.presentation.model.ShopUiModel

/**
 * @param inProgress true when data is being loaded
 * @param titleText title text for the screen
 * @param shops list of [ShopUiModel]s ordered by their isFeatured and name props
 * @param shouldNavigateToWayFinding true after the `InitiateWayFinding` is dispatched
 * @param merchStoreUrl URL for SixFlags' national Merch store
 * @param errorMessage text to show in case an error occurs
 */
@ImmutableModel
data class ShopListState internal constructor(
    val inProgress: Boolean,
    val titleText: String,
    val shops: List<ShopUiModel>,
    val merchStoreUrl: String,
    val shouldNavigateToWayFinding: Boolean,
    val errorMessage: String?,
) : ViewState {
    companion object {
        fun initState() = ShopListState(
            inProgress = false,
            titleText = "",
            shops = emptyList(),
            merchStoreUrl = MERCH_STORE_URL,
            shouldNavigateToWayFinding = false,
            errorMessage = null,
        )
    }
}
