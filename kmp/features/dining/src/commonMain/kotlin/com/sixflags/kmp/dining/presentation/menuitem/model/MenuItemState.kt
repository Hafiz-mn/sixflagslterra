package com.sixflags.kmp.dining.presentation.menuitem.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param showFooterActions true if the footer actions should be displayed (overrides [showCustomizeCta] value)
 * @param showCustomizeCta true if the Customize CTA should be displayed
 */
@ImmutableModel
data class MenuItemState(
    val inProgress: Boolean,
    val heroImageUrl: String,
    val calorieCaption: String,
    val description: String,
    val priceText: String,
    val itemExtras: List<MenuItemOptionUiModel>,
    val allergensText: String,
    val bagCtaText: String,
    val isBagCtaEnable: Boolean,
    val quantity: Int,
    val enableDecrementQtyCta: Boolean,
    val itemName: String,
    val shouldNavigateBack: Boolean,
    val shouldShowDeleteIcon: Boolean,
    val snackState: SnackState,
    val dialogState: DialogState,
    val showFooterActions: Boolean,
    internal val shouldDisplayCustomizeCta: Boolean,
) : ViewState {

    val showCustomizeCta: Boolean
        get() = showFooterActions && shouldDisplayCustomizeCta

    companion object {
        fun initState() = MenuItemState(
            inProgress = false,
            heroImageUrl = "",
            calorieCaption = "",
            description = "",
            priceText = "",
            itemExtras = emptyList(),
            allergensText = "",
            bagCtaText = "",
            isBagCtaEnable = false,
            quantity = 1,
            enableDecrementQtyCta = false,
            itemName = "",
            shouldNavigateBack = false,
            shouldShowDeleteIcon = false,
            snackState = SnackState.None,
            dialogState = DialogState.None,
            shouldDisplayCustomizeCta = false,
            showFooterActions = false,
        )
    }
}
