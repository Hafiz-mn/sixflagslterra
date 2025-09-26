package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassCreditApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassEligibleItems
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalApiModel
import com.sixflags.kmp.core.db.BagItemDbModel
import com.sixflags.kmp.core.db.FoodOrderCreditDbModel
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_DINNER
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_LUNCH
import com.sixflags.kmp.dining.data.FoodOrderingConstants.PAYMENT_TYPE_SNACK
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class BagRepositoryMapperTest : BaseTest<BagRepositoryMapper>() {

    override var underTest: BagRepositoryMapper = BagRepositoryMapper()

    @Test
    fun `given credits are applied when mapping bag items to api models then credits are added`() {
        val result = underTest.mapBagItemsToApiModels(fakeBagItems, fakeCredits)

        result.count() shouldBe 3
        result.count {
            it.diningCredits != null
        } shouldBe 3
    }

    @Test
    fun `given pass credits when mapped then correct values return`() {
        val result: List<FolioDiningPassCredits> = underTest.mapDiningPassCredits(
            VNDiningPassesApiModel(
                diningPasses = fakeDiningPasses,
                eligibleItems = fakeEligibleItems,
            ),
        )
        result.count().shouldBe(1)
    }

    @Test
    fun `given api data has no surcharge when totals are mapped surcharge returns 0`() {
        val fake = VNOrderTotalApiModel(
            subTotal = 1000,
            discount = 0,
            taxes = 0,
            tenders = 0,
            surcharge = null,
            totalDue = 1000,
        )
        val result = underTest.mapOrderTotals(fake)
        result.surcharge.shouldBe(0.0)

        val secondResult = underTest.mapOrderTotals(fake.copy(surcharge = 100))
        secondResult.surcharge.shouldBe(1.0)
    }
}

private val fakeCredits = listOf(
    FoodOrderCreditDbModel(
        id = "1",
        bagItemId = "1//1",
        creditType = MEAL.name,
        folioId = "1",
        tenderType = "asdp_meals",
        creditItemId = "1//1",
    ),
    FoodOrderCreditDbModel(
        id = "2",
        bagItemId = "2//1",
        creditType = SNACK.name,
        folioId = "2",
        tenderType = "asdp_snacks",
        creditItemId = "2//1",
    ),
    FoodOrderCreditDbModel(
        id = "3",
        bagItemId = "3//1",
        creditType = NONE.name,
        folioId = "3",
        tenderType = "unknown",
        creditItemId = "3//1",
    ),
)

val fakeBagItems = listOf(
    BagItemDbModel(
        id = "1",
        quantity = 1,
        modifiers = emptyList(),
        itemId = "1",
        unitPrice = 13.99,
    ),
    BagItemDbModel(
        id = "2",
        quantity = 1,
        modifiers = emptyList(),
        itemId = "2",
        unitPrice = 13.99,
    ),
    BagItemDbModel(
        id = "3",
        quantity = 1,
        modifiers = emptyList(),
        itemId = "3",
        unitPrice = 13.99,
    ),
)

private val fakeDiningPasses = listOf(
    VNDiningPassApiModel(
        folioId = "1234",
        credits = listOf(
            VNDiningPassCreditApiModel(
                creditId = "1234",
                diningPlanType = DiningCategoryApiModel.MEAL,
                tenderType = PAYMENT_TYPE_LUNCH,
                value = null,
                usedOn = null,
                currentServerTime = "2024-04-25T13:45:22.3",
                availability = "2024-04-25T13:45:22",
                delayTime = "",
                delayTimeLocked = false,
                isUnlimited = false,
            ),
            VNDiningPassCreditApiModel(
                creditId = "1234",
                diningPlanType = DiningCategoryApiModel.MEAL,
                tenderType = PAYMENT_TYPE_DINNER,
                value = 700,
                usedOn = null,
                currentServerTime = "2024-04-25T13:45:22.3",
                availability = "2024-04-25T13:45:22",
                delayTime = "",
                delayTimeLocked = false,
                isUnlimited = false,
            ),
            VNDiningPassCreditApiModel(
                creditId = "1234",
                diningPlanType = DiningCategoryApiModel.SNACK,
                tenderType = PAYMENT_TYPE_SNACK,
                value = 400,
                usedOn = null,
                currentServerTime = "2024-04-25T13:45:22.3",
                availability = "2024-04-25T13:45:22",
                delayTime = "",
                delayTimeLocked = false,
                isUnlimited = false,
            ),
            VNDiningPassCreditApiModel(
                creditId = "1234",
                diningPlanType = DiningCategoryApiModel.UNKNOWN,
                tenderType = "other",
                value = 400,
                usedOn = null,
                currentServerTime = "2024-04-25T13:45:22.3",
                availability = "2024-04-25T13:45:22",
                delayTime = "",
                delayTimeLocked = false,
                isUnlimited = false,
            ),
        ),

        folioName = "Jack",
        passType = "Season",
    ),
)
private val fakeEligibleItems = listOf(
    VNDiningPassEligibleItems(
        quantity = 1,
        currentPriceInCents = 12,
        name = "Burger",
        uuid = "Burger1",
        diningPlanType = DiningCategoryApiModel.MEAL.diningCategoryName,
    ),
)
