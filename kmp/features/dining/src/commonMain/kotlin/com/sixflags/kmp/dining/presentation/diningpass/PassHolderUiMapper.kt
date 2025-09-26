package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.CreditStatus
import com.sixflags.kmp.core.domain.restaurant.model.CreditType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.EligibleItemsModel
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.data.model.RestaurantConstants
import com.sixflags.kmp.dining.presentation.diningpass.model.CreditDetailsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.EligibleItemsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.PassDetailsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.UiCreditStatus
import com.sixflags.kmp.dining.presentation.diningpass.model.UiCreditType

@Suppress("ktlint:standard:max-line-length")
internal class PassHolderUiMapper(
    private val stringResolver: StringResolver,
) {
    fun mapPassHolders(
        bag: Bag,
        menuItems: List<RestaurantMenuItem.RichMenuItem>,
        hasMealCredits: Boolean,
        hasSnackCredits: Boolean,
        availableCredits: List<FolioDiningPassCredits>,
    ): List<PassDetailsUiModel> {
        val credits = availableCredits.map { folios ->
            val item = folios.passHolderDetails.run {
                val mealCount = this.credits.count { it.type == DiningCategoryApiModel.MEAL.diningCategoryName }
                val snackCount = this.credits.count { it.type == DiningCategoryApiModel.SNACK.diningCategoryName }
                val title = when {
                    mealCount > 0 && snackCount > 0 -> stringResolver.resolve(
                        StringAssetIdentifiers.SELECTDININGPASSSCREEN_TITLE_MEALANDSNACK,
                        arrayOf(title, mealCount, snackCount),
                    )

                    mealCount > 0 -> stringResolver.resolve(
                        StringAssetIdentifiers.SELECTDININGPASSSCREEN_TITLE_MEALONLY,
                        arrayOf(title, mealCount),
                    )

                    snackCount > 0 -> stringResolver.resolve(
                        StringAssetIdentifiers.SELECTDININGPASSSCREEN_TITLE_SNACKONLY,
                        arrayOf(title, snackCount),
                    )

                    else -> title
                }
                PassDetailsUiModel(
                    title = title,
                    credits = this.credits.map { credit ->
                        val isPreSelectedCredit =
                            bag.addedCredits.firstOrNull { bagItem -> bagItem.creditId == credit.creditId && bagItem.folioId == folios.folioId } != null

                        val eligibleItems = mapEligibleItems(
                            credit.creditId,
                            credit.eligibleItems,
                            credit.type,
                            bag,
                            menuItems,
                            hasMealCredits,
                            hasSnackCredits,
                            isPreSelectedCredit,
                        )
                        val newItem = eligibleItems.map { item ->
                            if (eligibleItems.any { it.isSelected }) {
                                val enableCTA = item.isSelected
                                item.copy(enableCTA = enableCTA)
                            } else {
                                item
                            }
                        }
                        val newEligibleItem = if (credit.status.type == CreditType.AVAILABLE) {
                            newItem
                        } else {
                            emptyList()
                        }
                        CreditDetailsUiModel(
                            creditId = credit.creditId,
                            title = stringResolver.resolve(
                                StringAssetIdentifiers.SELECTDININGPASSSCREEN_CREDITAVAILABLE,
                                arrayOf(credit.type),
                            ),
                            status = mapCreditStatus(credit.status),
                            eligibleItems = newEligibleItem,
                            isSelected = isPreSelectedCredit,
                            type = credit.type,
                        )
                    },
                    mealCreditCount = mealCount,
                    snackCreditCount = snackCount,
                )
            }
            item
        }

        val eligibleItemsSelected = credits.flatMap { it.credits }.flatMap { it.eligibleItems }.filter { it.isSelected }
        val mappedCredits = credits.map { passDetailsUiModel ->
            val newCredits = passDetailsUiModel.credits.map { creditDetailsUiModel ->
                val newEligibleItems = creditDetailsUiModel.eligibleItems.map { eligibleItemsUiModel ->
                    val selectedItem = eligibleItemsSelected.firstOrNull { it.creditItemId == eligibleItemsUiModel.creditItemId }
                    if (selectedItem != null) {
                        eligibleItemsUiModel.copy(enableCTA = selectedItem == eligibleItemsUiModel)
                    } else {
                        eligibleItemsUiModel
                    }
                }
                creditDetailsUiModel.copy(eligibleItems = newEligibleItems)
            }
            passDetailsUiModel.copy(credits = newCredits)
        }
        return mappedCredits
    }

    fun mapEligibleItems(
        creditId: String,
        eligibleItems: List<EligibleItemsModel>,
        creditType: String,
        bag: Bag,
        menuItems: List<RestaurantMenuItem.RichMenuItem>,
        hasMealCredits: Boolean,
        hasSnackCredits: Boolean,
        isPreSelectedCredit: Boolean,
    ): List<EligibleItemsUiModel> {
        var creditItemId: String? = null
        var selectedCreditId: String? = null
        val items = eligibleItems.mapIndexed { index, it ->
            val isSnack = it.diningPlanType == RestaurantConstants.DINING_PLAN_SNACK
            val isMeal = it.diningPlanType == RestaurantConstants.DINING_PLAN_MEAL
            val enableCTA = when {
                isMeal -> creditType == DiningCategoryApiModel.MEAL.diningCategoryName
                isSnack -> creditType == DiningCategoryApiModel.MEAL.diningCategoryName || creditType == DiningCategoryApiModel.SNACK.diningCategoryName
                else -> false
            }
            val creditIndexItemId = getIndexItemID(it.uuid, creditId)

            val id = "$creditId.${it.uuid}.$creditIndexItemId"
            val preSelectedItem = bag.addedCredits.firstOrNull {
                it.creditItemId == creditIndexItemId
            }
            creditItemId = preSelectedItem?.creditItemId
            val isSelected =
                isPreSelectedCredit && preSelectedItem != null && preSelectedItem.creditId == creditId && preSelectedItem.creditItemId == creditIndexItemId
            selectedCreditId = preSelectedItem?.creditId
            val indexedId = "${it.uuid}$creditId//$index"
            EligibleItemsUiModel(
                indexedId = indexedId,
                id = id,
                title = it.title,
                quantity = it.quantity,
                price = CurrencyFormatter.format(it.price),
                uuid = it.uuid,
                diningPlanType = it.diningPlanType,
                enableCTA = enableCTA,
                isSelected = isSelected,
                diningPassMealUiModel = mapBag(
                    bag,
                    menuItems,
                    hasMealCredits,
                    hasSnackCredits,
                    creditIndexItemId,
                ).first { mealUiModel -> mealUiModel.itemId == it.uuid },
                creditId = creditId,
                creditItemId = creditIndexItemId,
            )
        }

        val isItemSelected = items.any { it.isSelected }
        return if (isItemSelected || creditItemId == null) {
            items
        } else {
            val uuid = creditItemId?.split("//")?.get(0)
            if (uuid != null) {
                items.mapIndexed { index, item ->
                    if (index == 0 && item.creditId == selectedCreditId) {
                        item.copy(isSelected = true)
                    } else {
                        item
                    }
                }
            } else {
                items
            }
        }
    }

    private val alreadyConvertedList = mutableListOf<String>()
    private fun getIndexItemID(uuid: String, creditId: String): String {
        val creditItemId = "$creditId.$uuid"
        val alreadyConvertedCount = alreadyConvertedList.count { it == creditItemId }
        val id = "$uuid//$alreadyConvertedCount"
        alreadyConvertedList.add(creditItemId)
        return id
    }

    fun mapCreditStatus(status: CreditStatus): UiCreditStatus {
        return when (status.type) {
            CreditType.COOLING_OFF -> {
                UiCreditStatus(UiCreditType.COOLING_OFF).apply {
                    val subtitle = stringResolver.resolve(
                        StringAssetIdentifiers.SELECTDININGPASSSCREEN_CREDITSAVAILABLEAFTER,
                        arrayOf(status.remainingMinutes),
                    )
                    this.subtitle = subtitle
                }
            }

            CreditType.UNAVAILABLE -> {
                UiCreditStatus(UiCreditType.UNAVAILABLE).apply {
                    val subtitle = stringResolver.resolve(
                        StringAssetIdentifiers.SELECTDININGPASSSCREEN_CREDITSAVAILABLEAFTERMEAL,
                        arrayOf(status.remainingMinutes),
                    )
                    this.subtitle = subtitle
                }
            }

            CreditType.REDEEMED -> UiCreditStatus(UiCreditType.REDEEMED)
            CreditType.AVAILABLE -> UiCreditStatus(UiCreditType.AVAILABLE)
            CreditType.UNEXPECTED -> UiCreditStatus(UiCreditType.UNEXPECTED)
        }
    }

    fun mapBag(
        bag: Bag,
        menuItems: List<RestaurantMenuItem.RichMenuItem>,
        hasMealCredits: Boolean,
        hasSnackCredits: Boolean,
        creditItemId: String,
    ): List<DiningPassMealUiModel> {
        // A list of the line item IDs that have had a credit applied to them.
        val lineItemCreditIds = bag.addedCredits.map { it.indexedLineItemId }

        return bag.items.mapNotNull { bagItem ->
            val menuItem = menuItems.firstOrNull { it.id == bagItem.itemId }
            // We need to ensure we only display menu options that have dining plan available.
            val isSnack = menuItem?.diningPlanType == DiningPlanType.SNACK
            val isMeal = menuItem?.diningPlanType == DiningPlanType.MEAL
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
                        creditItemId = creditItemId,
                    )
                }
            } else {
                null
            }
        }.flatten()
    }

    fun mapSelectedCredits(
        menuItems: List<RestaurantMenuItem.RichMenuItem>,
        bag: Bag,
    ): List<DiningPassMealUiModel> {
        val mappedItems = bag.addedCredits.map {
            it.creditItemId.split("//")[0]
        }
        return mappedItems.map { itemId ->
            val menuItem = menuItems.firstOrNull { it.id == itemId }
            DiningPassMealUiModel(
                indexedLineItemId = itemId,
                itemId = itemId,
                name = menuItem!!.name,
                priceText = CurrencyFormatter.format(menuItem.baseCost),
                hasCreditApplied = true,
                diningPlanLabel = menuItem.diningPlanType.mapLabel(),
                enableApplyCTA = true,
                creditItemId = itemId,
            )
        }
    }

    private fun DiningPlanType.mapLabel(): String {
        return when (this) {
            DiningPlanType.NONE -> ""
            DiningPlanType.SNACK -> stringResolver.resolve(StringAssetIdentifiers.DININGPASS_LABEL_SNACK)
            DiningPlanType.MEAL -> stringResolver.resolve(StringAssetIdentifiers.DININGPASS_LABEL_MEAL)
        }
    }
}
