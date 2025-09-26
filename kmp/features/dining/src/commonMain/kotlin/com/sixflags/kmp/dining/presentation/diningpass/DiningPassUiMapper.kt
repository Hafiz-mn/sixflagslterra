package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.APPLYCREDIT_MEALPLAN_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.APPLYCREDIT_SNACKPLAN_TEXT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DININGPASS_LABEL_MEAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.DININGPASS_LABEL_SNACK
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.PassHolderUiModel

internal class DiningPassUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapBag(
        bag: Bag,
        menuItems: List<RichMenuItem>,
        hasMealCredits: Boolean,
        hasSnackCredits: Boolean,
    ): List<DiningPassMealUiModel> {
        // A list of the line item IDs that have had a credit applied to them.
        val lineItemCreditIds = bag.addedCredits.map { it.indexedLineItemId }

        return bag.items.mapIndexedNotNull { index, bagItem ->
            val menuItem = menuItems.firstOrNull { it.id == bagItem.itemId }
            // We need to ensure we only display menu options that have dining plan available.
            val isSnack = menuItem?.diningPlanType == SNACK
            val isMeal = menuItem?.diningPlanType == MEAL
            if (isMeal || isSnack) {
                val enableApplyCta = when {
                    isMeal -> hasMealCredits
                    isSnack -> hasSnackCredits || hasMealCredits
                    else -> false
                }
                // If a line item has a quantity of > 1 then we need to generate a ui model for quantity
                // of that line item, so that a dinging credit can be added to each one. Otherwise
                // if a line item has a quantity of 3, we would only be able to apply the credit
                // to the item (all 3) as opposed to each item of that line.

                val indexedItemId = getIndexItemID(bagItem.itemId)
                (1..bagItem.quantity).map { index ->
                    val indexedLineItemId = "${bagItem.lineId}//$index"
                    DiningPassMealUiModel(
                        indexedLineItemId = indexedLineItemId,
                        itemId = bagItem.itemId,
                        name = menuItem!!.name, // Safe double bang as above if statement validates mealItem is not null
                        priceText = CurrencyFormatter.format(menuItem.baseCost),
                        hasCreditApplied = indexedLineItemId in lineItemCreditIds,
                        diningPlanLabel = menuItem.diningPlanType.mapLabel(),
                        enableApplyCTA = enableApplyCta,
                        creditItemId = indexedItemId,
                    )
                }
            } else {
                null
            }
        }.flatten()
    }

    private val alreadyConvertedList = mutableListOf<String>()
    private fun getIndexItemID(uuid: String): String {
        val alreadyConvertedCount = alreadyConvertedList.count { it == uuid }
        val id = "$uuid//$alreadyConvertedCount"
        alreadyConvertedList.add(uuid)
        return id
    }

    fun mapCreditsToHolders(
        folios: List<Folio>,
        folioDiningCredits: List<FolioDiningPassCredits>,
        menuItemPlanType: DiningPlanType,
    ): List<PassHolderUiModel> {
        return folioDiningCredits.map { folioCredit ->
            val passHolder = folios.first { folio -> folio.id == folioCredit.folioId }
            folioCredit.credits
                .filterApplicableCredits(menuItemPlanType)
                .groupBy { it.creditType }
                .filter { it.key != NONE } // We are only interested in MEAL or SNACK credits
                .map { (diningType, credits) ->
                    PassHolderUiModel(
                        id = UUID.randomUUIDAsString(),
                        label = diningType.mapLabel(passHolder.ownerName, credits.count()),
                        creditIds = credits.map { it.creditId },
                        isSelected = false,
                    )
                }
                .sortedBy { it.label }
        }.flatten()
    }

    private fun DiningPlanType.mapLabel(name: String, quantity: Int): String {
        val args = arrayOf<Any>(name, quantity.toString())
        return when (this) {
            NONE -> ""
            SNACK -> stringResolver.resolve(APPLYCREDIT_SNACKPLAN_TEXT, args)
            MEAL -> stringResolver.resolve(APPLYCREDIT_MEALPLAN_TEXT, args)
        }
    }

    private fun DiningPlanType.mapLabel(): String {
        return when (this) {
            NONE -> ""
            SNACK -> stringResolver.resolve(DININGPASS_LABEL_SNACK)
            MEAL -> stringResolver.resolve(DININGPASS_LABEL_MEAL)
        }
    }

    private fun List<DiningPassCredit>.filterApplicableCredits(menuItemType: DiningPlanType): List<DiningPassCredit> {
        // When the menuItemType is MEAL, then only MEAL CREDITS can be applied. Where as
        // when the menuItemType is SNACK, then both MEAL CREDITS and SNACK CREDITS can be applied
        // as a MEAL CREDIT has a higher monetary value.
        return filter {
            when (menuItemType) {
                MEAL -> it.creditType == MEAL
                SNACK -> true
                else -> false
            }
        }
    }
}
