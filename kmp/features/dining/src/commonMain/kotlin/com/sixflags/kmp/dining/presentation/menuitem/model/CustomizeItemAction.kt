package com.sixflags.kmp.dining.presentation.menuitem.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class CustomizeItemAction : ViewAction {

    /** Invoked when a menu item ingredients check box is clicked **/
    data class ToggleItem(val id: String) : CustomizeItemAction()

    /** Invoked when the update CTA is clicked to update the selected items **/
    data object Update : CustomizeItemAction()

    /** Invoked when the user leaves the screen without clicking the Update CTA. Will revert any changes made **/
    data object ResetSelection : CustomizeItemAction()
}
