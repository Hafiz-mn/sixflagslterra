package com.sixflags.kmp.dining.presentation.bag

import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_NOINGREDIENT
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.extension.labelText
import com.sixflags.kmp.dining.presentation.bag.model.BagItemUiModel

internal class BagUiMapper(
    private val stringResolver: StringResolver,
) {

    /**
     * @param prefixQty when true will prefix the quantity to the menu item name. (I.E 3x Fries instead of Fries)
     */
    fun mapBagItems(
        bag: Bag,
        menuItems: List<RichMenuItem>,
        prefixQty: Boolean = false,
    ): List<BagItemUiModel> {
        return bag.items.map { bagLineItem ->
            val menuItem = menuItems.first { it.id == bagLineItem.itemId }
            BagItemUiModel(
                itemId = bagLineItem.itemId,
                lineId = bagLineItem.lineId,
                title = if (prefixQty) "${bagLineItem.quantity}x ${menuItem.name}" else menuItem.name,
                price = CurrencyFormatter.format(bagLineItem.subTotal),
                quantity = bagLineItem.quantity,
                captions = mapCaptions(bagLineItem, menuItem),
                diningPlanText = menuItem.diningPlanType.labelText(stringResolver),
            )
        }.sortedBy { it.lineId }
    }

    private fun mapCaptions(
        bagLineItem: BagLineItem,
        menuItem: RichMenuItem,
    ): List<String> {
        // Find all the ingredients that are in the modifierIds to determine which ones the
        // user has de-selected. (internally we are keeping track of the de-selected ingredient IDs
        // so the bagLineItem.modifierIds will have any ingredient IDs that the user has de-selected).
        val deselectedIngredients = menuItem.ingredients.filter { it.id in bagLineItem.modifierIds }
            .map { menuOption ->
                stringResolver.resolve(BAG_CONTENT_NOINGREDIENT, arrayOf(menuOption.name))
            }
        // Next find all the rest of the options that have been selected. Whether they are extras,
        // flavours or combo selections is irrelevant at this point, we just need to know all of
        // the selected items to display.
        val menuExtras = menuItem.extras + menuItem.flavors + menuItem.combos.flatMap { it.options }
        val extras = bagLineItem.modifierIds
            .mapNotNull { modifierId -> menuExtras.firstOrNull { modifierId.contains(it.id) } }
            .map { menuOption -> menuOption.name }
        return extras + deselectedIngredients
    }
}
