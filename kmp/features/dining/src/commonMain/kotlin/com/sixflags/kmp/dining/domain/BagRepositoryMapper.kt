package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.BagItemApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel.MEAL
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel.SNACK
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel.UNKNOWN
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCreditApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassCreditApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassEligibleItems
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalApiModel
import com.sixflags.kmp.core.db.BagItemDbModel
import com.sixflags.kmp.core.db.FoodOrderCreditDbModel
import com.sixflags.kmp.core.db.dao.model.VNTokenDbModel
import com.sixflags.kmp.core.domain.model.MODIFIER_ID_DIVIDER
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagDiningCredit
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.CreditDetailsModel
import com.sixflags.kmp.core.domain.restaurant.model.CreditStatus
import com.sixflags.kmp.core.domain.restaurant.model.CreditType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.EligibleItemsModel
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.PassHolderDetails
import com.sixflags.kmp.core.extensions.removeWhere
import com.sixflags.kmp.core.utils.centsToDollars
import com.sixflags.kmp.core.utils.parseDateTime
import com.sixflags.kmp.core.utils.parseDateTimeMillis
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_DINNER
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_LUNCH
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_SNACK
import com.soywiz.klock.DateTime

internal class BagRepositoryMapper {
    fun mapBagItems(
        items: List<BagItemDbModel>,
        credits: List<FoodOrderCreditDbModel>,
    ): Bag {
        return Bag(
            items = items.map(::mapBagItem),
            addedCredits = credits.map(::mapCredit),
        )
    }

    fun mapTokenToApiModel(token: VNTokenDbModel): VNAccessTokenApiModel {
        return VNAccessTokenApiModel(
            userId = token.userId,
            deviceId = token.deviceId,
            authToken = token.authToken,
            authTokenSecret = token.authTokenSecret,
            secretId = token.secretId,
        )
    }

    fun mapBagItemsToApiModels(
        items: List<BagItemDbModel>,
        diningCredits: List<FoodOrderCreditDbModel>,
    ): List<BagItemApiModel> {
        val alreadyAssignedCreditItem = mutableListOf<Pair<String, String>>()
        return items.map {
            val item = mapBagItemToApiModel(it, diningCredits, alreadyAssignedCreditItem)
            alreadyAssignedCreditItem.addAll(item.second)
            item.first
        }.flatten()
    }

    fun mapOrderTotals(bagTotalApiModel: VNOrderTotalApiModel): BagTotal {
        return BagTotal(
            subTotal = bagTotalApiModel.subTotal.centsToDollars(),
            discount = bagTotalApiModel.discount.centsToDollars(),
            tax = bagTotalApiModel.taxes.centsToDollars(),
            totalDue = bagTotalApiModel.totalDue.centsToDollars(),
            tenders = bagTotalApiModel.tenders.centsToDollars(),
            surcharge = bagTotalApiModel.surcharge?.centsToDollars() ?: 0.0,
        )
    }

    fun mapDiningPassCredits(passes: VNDiningPassesApiModel): List<FolioDiningPassCredits> {
        return passes.diningPasses.map { apiModel ->
            FolioDiningPassCredits(
                folioId = apiModel.folioId,
                credits = mapDiningCredits(apiModel.folioId, apiModel.credits),
                passHolderDetails =
                PassHolderDetails(
                    title = if (!apiModel.folioName.isNullOrEmpty()) apiModel.folioName!! else apiModel.passType,
                    credits =
                    mapCredits(
                        apiModel.credits.removeWhere { it.tenderType == UNKNOWN.diningCategoryName },
                        passes.eligibleItems,
                    ),
                ),
            )
        }
    }

    private fun mapCredits(
        credits: List<VNDiningPassCreditApiModel>,
        eligibleItems: List<VNDiningPassEligibleItems>,
    ): List<CreditDetailsModel> {
        return credits.map {
            val status = getCreditStatus(it)
            println(status)
            CreditDetailsModel(
                creditId = it.creditId,
                type = it.diningPlanType.diningCategoryName,
                status = getCreditStatus(it),
                eligibleItems = mapEligibleItems(eligibleItems, it.creditId),
            )
        }
    }

    private fun mapEligibleItems(
        eligibleItems: List<VNDiningPassEligibleItems>,
        creditId: String,
    ): List<EligibleItemsModel> = eligibleItems.mapIndexed { index, it ->
        EligibleItemsModel(
            title = it.name,
            quantity = it.quantity,
            price = it.currentPriceInCents.centsToDollars(),
            uuid = it.uuid,
            diningPlanType = it.diningPlanType,
            creditItemId = getIndexItemID(it.uuid, creditId),
        )
    }

    private val alreadyConvertedList = mutableListOf<String>()

    private fun getIndexItemID(
        uuid: String,
        creditId: String,
    ): String {
        val creditItemId = "$creditId.$uuid"
        val alreadyConvertedCount = alreadyConvertedList.count { it == creditItemId }
        val id = "$uuid//$alreadyConvertedCount"
        alreadyConvertedList.add(creditItemId)
        return id
    }

    private fun getCreditStatus(credit: VNDiningPassCreditApiModel): CreditStatus =
        when {
            !credit.usedOn.isNullOrEmpty() -> CreditStatus(CreditType.REDEEMED)
            credit.delayTimeLocked &&
                !serverTimeMoreEqualToAvailability(
                    credit.currentServerTime.parseDateTimeMillis(),
                    credit.availability.parseDateTime(),
                )
            ->
                CreditStatus(CreditType.COOLING_OFF).apply {
                    val timeRemaining =
                        credit.availability.parseDateTime() - credit.currentServerTime.parseDateTimeMillis()
                    this.remainingMinutes = timeRemaining.millisecondsInt / 60000
                }

            serverTimeMoreEqualToAvailability(
                credit.currentServerTime.parseDateTimeMillis(),
                credit.availability.parseDateTime(),
            ) -> CreditStatus(CreditType.AVAILABLE)

            !credit.delayTimeLocked ->
                CreditStatus(CreditType.UNAVAILABLE).apply {
                    this.remainingMinutes = timeStringToMinutes(credit.delayTime)
                }

            else -> CreditStatus(CreditType.UNEXPECTED)
        }

    private fun serverTimeMoreEqualToAvailability(
        serverTime: DateTime,
        availabilityTime: DateTime,
    ): Boolean {
        return serverTime >= availabilityTime
    }

    private fun timeStringToMinutes(timeString: String): Int {
        val parts = timeString.split(":")
        if (parts.size != 3) {
            throw IllegalArgumentException("Invalid time format")
        }

        val hours = parts[0].toInt()
        val minutes = parts[1].toInt()
        val seconds = parts[2].toInt()

        return hours * 60 + minutes + if (seconds >= 30) 1 else 0
    }

    private fun mapDiningCredits(
        folioId: String,
        credits: List<VNDiningPassCreditApiModel>,
    ): List<DiningPassCredit> {
        return credits.filter { creditApiModel ->
            creditApiModel.tenderType == PAYMENT_TYPE_SNACK ||
                creditApiModel.tenderType == PAYMENT_TYPE_DINNER ||
                creditApiModel.tenderType == PAYMENT_TYPE_LUNCH
        }.map { credit ->
            DiningPassCredit(
                folioId = folioId,
                creditId = credit.creditId,
                creditType = mapCreditType(credit.diningPlanType),
                tenderType = credit.tenderType,
                value = credit.value ?: 0,
            )
        }
    }

    private fun mapCreditType(type: DiningCategoryApiModel): DiningPlanType {
        return when (type) {
            MEAL -> DiningPlanType.MEAL
            SNACK -> DiningPlanType.SNACK
            UNKNOWN -> DiningPlanType.NONE
        }
    }

    private fun mapCredit(credit: FoodOrderCreditDbModel): BagDiningCredit {
        return BagDiningCredit(
            creditId = credit.id,
            indexedLineItemId = credit.bagItemId,
            creditType = DiningPlanType.valueOf(credit.creditType),
            folioId = credit.folioId,
            creditItemId = credit.creditItemId,
        )
    }

    private fun mapBagItemToApiModel(
        item: BagItemDbModel,
        diningCredits: List<FoodOrderCreditDbModel>,
        alreadyAssignedCreditItem: MutableList<Pair<String, String>>,
    ): Pair<List<BagItemApiModel>, MutableList<Pair<String, String>>> {
        // If the bag item has a quantity greater than 1, we need to split this into separate API
        // models as the API is expecting the line items added singularly with a quantity of 1. This
        // also ties in with dining pass, where if dining pass has been added to for example 1 of 3
        // then these need split apart and the credit added to the single item, rather than the
        // 3x item.
        val countedItems = mutableListOf<String>()
        val creditAppliedItems =
            diningCredits.filter {
                val uuid = it.creditItemId.split("//")[0]
                if (uuid == item.itemId) {
                    if (alreadyAssignedCreditItem.contains(Pair(it.id, item.itemId))) {
                        false
                    } else {
                        if (countedItems.size < item.quantity) {
                            countedItems.add(it.id)
                            alreadyAssignedCreditItem.add(Pair(it.id, item.itemId))
                            true
                        } else {
                            false
                        }
                    }
                } else {
                    false
                }
            }.toMutableList()

        val items = (1L..item.quantity).map { index ->
            // If we have a credit for this bag line item, then add it to the API model so that this
            // can calculate the totals with this credit redeemed.
            val creditApplied =
                diningCredits.firstOrNull {
                    // When the credit gets stored, we append the index of the quantity to the bagItemId
                    // in order to identify when a dining credit has been added to say 1 of the 3x items
                    // in this line item.
                    if (creditAppliedItems.contains(it)) {
                        creditAppliedItems.remove(it)
                        it.creditItemId.contains(item.itemId)
                    } else {
                        false
                    }
                }?.let { credit ->
                    val creditType =
                        mapCreditTypeToApiModel(DiningPlanType.valueOf(credit.creditType))
                    listOf(
                        DiningCreditApiModel(
                            id = credit.id,
                            folioId = credit.folioId,
                            diningCategory = creditType,
                            tenderType = credit.tenderType,
                            asdpType = creditType,
                        ),
                    )
                }
            BagItemApiModel(
                uuid = item.itemId,
                quantity = 1,
                modifiers = item.modifiers.map(::mapMenuItemModifier),
                diningCredits = creditApplied,
            )
        }

        return Pair(items, alreadyAssignedCreditItem)
    }

    private fun mapCreditTypeToApiModel(type: DiningPlanType): DiningCategoryApiModel {
        return when (type) {
            DiningPlanType.NONE -> UNKNOWN
            DiningPlanType.MEAL -> MEAL
            DiningPlanType.SNACK -> SNACK
        }
    }

    private fun mapMenuItemModifier(modifier: MenuItemModifier): BagItemApiModel {
        return BagItemApiModel(
            // Some modifiers (like combos) have an identifier prefixed to the ID in order
            // to uniquely identify them across groups of modifiers. We need to ensure we
            // remove that before sending it to the API.
            uuid = modifier.id.substringAfter(MODIFIER_ID_DIVIDER),
            quantity = 1,
            type =
            modifier.modifierType.name.lowercase().replaceFirstChar {
                if (it.isLowerCase()) it.titlecase() else it.toString()
            },
        )
    }

    private fun mapBagItem(dbModel: BagItemDbModel): BagLineItem {
        return BagLineItem(
            lineId = dbModel.id,
            itemId = dbModel.itemId,
            quantity = dbModel.quantity.toInt(),
            modifierIds = dbModel.modifiers.map { it.id },
            subTotal = dbModel.unitPrice * dbModel.quantity.toDouble(),
        )
    }
}

private const val ITEM_ID_DIVIDER = "//"
