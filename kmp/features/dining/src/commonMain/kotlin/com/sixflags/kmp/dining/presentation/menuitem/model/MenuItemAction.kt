package com.sixflags.kmp.dining.presentation.menuitem.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class MenuItemAction : ViewAction {

    /** Invoked when the user clicks the checkbox of toggle switch for a menu item **/
    data class ToggleOption(val itemId: String) : MenuItemAction()

    /** Invoked when the user clicks the `+` CTA to increase the menu item quantity **/
    data object IncrementQuantity : MenuItemAction()

    /** Invoked when the user clicks the `-` CTA to decrease the menu item quantity **/
    data object DecrementQuantity : MenuItemAction()

    /** Invoked when the user clicks add to bag CTA */
    data object AddToBag : MenuItemAction()

    /** Invoked when the user clicks on the delete icon in the header */
    data object DeleteItem : MenuItemAction()
}
