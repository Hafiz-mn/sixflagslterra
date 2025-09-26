package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagDiningCredit
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.CreditStatus
import com.sixflags.kmp.core.domain.restaurant.model.CreditType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPassCredit
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.EligibleItemsModel
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.PassHolderDetails
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.diningpass.model.UiCreditType
import org.koin.test.get
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class PassHolderUiMapperTest : BaseTest<PassHolderUiMapper>() {

    override lateinit var underTest: PassHolderUiMapper

    fun getFakeMenuItems() = listOf(
        RestaurantMenuItem.RichMenuItem(
            id = "itemId1",
            name = "Item 1",
            description = "Delicious item",
            calories = "200",
            imageUrl = "http://image.url",
            baseCost = 10.0,
            flavors = emptyList(),
            extras = emptyList(),
            ingredients = emptyList(),
            diningPlanType = DiningPlanType.MEAL,
            allergens = null,
            combos = emptyList(),
        ),
        RestaurantMenuItem.RichMenuItem(
            id = "itemId2",
            name = "Item 2",
            description = "Yummy item",
            calories = "250",
            imageUrl = "http://image2.url",
            baseCost = 15.0,
            flavors = emptyList(),
            extras = emptyList(),
            ingredients = emptyList(),
            diningPlanType = DiningPlanType.SNACK,
            allergens = null,
            combos = emptyList(),
        ),
    )

    @Test
    fun `given pass holders with meal credits, they are mapped correctly`() {
        // Arrange
        createMapper()
        val bag = Bag(
            items = listOf(BagLineItem("lineId", "itemId", 1, emptyList(), 10.0)),
            addedCredits = listOf(BagDiningCredit("creditId", "folioId", "lineId//1", DiningPlanType.MEAL, "creditItemId")),
        )

        val availableCredits = listOf(
            FolioDiningPassCredits(
                folioId = "folioId",
                credits = listOf(
                    DiningPassCredit(
                        creditId = "creditId1",
                        folioId = "folioId",
                        creditType = DiningPlanType.MEAL,
                        tenderType = "asdp_meals",
                        value = 100,
                    ),
                ),
                passHolderDetails = PassHolderDetails(
                    title = "David Pass Holder",
                    credits = emptyList(), // This will be populated dynamically based on the eligible items
                ),
            ),
        )

        // Act
        val result = underTest.mapPassHolders(
            bag = bag,
            menuItems = getFakeMenuItems(),
            hasMealCredits = true,
            hasSnackCredits = false,
            availableCredits = availableCredits,
        )

        val firstItem = result.first()
        // Assert and confirm with the pass holder details
        assertEquals("David Pass Holder", firstItem.title)
    }

    @Test
    fun `given no credits, pass holders are mapped to an empty list`() {
        // Arrange
        createMapper()
        val bag = Bag(
            items = emptyList(),
            addedCredits = emptyList(),
        )

        val menuItems = emptyList<RestaurantMenuItem.RichMenuItem>()
        val availableCredits = emptyList<FolioDiningPassCredits>()

        // Act
        val result = underTest.mapPassHolders(
            bag = bag,
            menuItems = menuItems,
            hasMealCredits = false,
            hasSnackCredits = false,
            availableCredits = availableCredits,
        )

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    fun `given available credit status, it is mapped correctly`() {
        // Arrange
        createMapper()
        val creditStatus = CreditStatus(CreditType.AVAILABLE, 0)

        // Act
        val result = underTest.mapCreditStatus(creditStatus)

        // Assert
        assertEquals(UiCreditType.AVAILABLE, result.type)
    }

    @Test
    fun `given redeemed credit status, it is mapped correctly`() {
        // Arrange
        createMapper()
        val creditStatus = CreditStatus(CreditType.REDEEMED, 0)

        // Act
        val result = underTest.mapCreditStatus(creditStatus)

        // Assert
        assertEquals(UiCreditType.REDEEMED, result.type)
    }

    @Test
    fun `given eligible items with no credits applied, they are mapped correctly`() {
        // Arrange
        createMapper()
        val bag = Bag(
            items = listOf(BagLineItem("lineId", "itemId1", 2, emptyList(), 10.0)),
            addedCredits = emptyList(),
        )

        val eligibleItems = listOf(
            EligibleItemsModel(
                title = "Eligible Item 1",
                quantity = 1,
                price = 5.0,
                uuid = "itemId1",
                diningPlanType = "Meals",
                creditItemId = "creditItemId1",
            ),
        )

        // Act
        val result = underTest.mapEligibleItems(
            creditId = "creditId",
            eligibleItems = eligibleItems,
            creditType = DiningCategoryApiModel.MEAL.diningCategoryName,
            bag = bag,
            menuItems = getFakeMenuItems(),
            hasMealCredits = true,
            hasSnackCredits = false,
            isPreSelectedCredit = false,
        )

        // Assert
        assertEquals(1, result.size)
        assertEquals("Eligible Item 1", result.first().title)
        assertTrue(result.first().enableCTA)
        assertTrue(!result.first().isSelected)
    }

    @Test
    fun `given multiple items in bag, they are mapped correctly with multiple quantities`() {
        // Arrange
        createMapper()
        val bag = Bag(
            items = listOf(
                BagLineItem("lineId1", "itemId1", 2, emptyList(), 10.0),
                BagLineItem("lineId2", "itemId2", 1, emptyList(), 15.0),
            ),
            addedCredits = listOf(
                BagDiningCredit("creditId", "folioId", "lineId1//1", DiningPlanType.MEAL, "creditItemId1"),
            ),
        )

        // Act
        val result = underTest.mapBag(
            bag = bag,
            menuItems = getFakeMenuItems(),
            hasMealCredits = true,
            hasSnackCredits = true,
            creditItemId = "creditItemId",
        )

        // Assert
        assertEquals(3, result.size)
        assertEquals("Item 1", result[0].name)
        assertTrue(result[0].hasCreditApplied)
        assertEquals("Item 1", result[1].name)
        assertEquals("Item 2", result[2].name)
    }

    @Test
    fun `given no eligible credits and no credits applied, pass holders are mapped to empty credits`() {
        // Arrange
        createMapper()
        val bag = Bag(
            items = listOf(BagLineItem("lineId", "itemId", 1, emptyList(), 10.0)),
            addedCredits = emptyList(),
        )

        val availableCredits = emptyList<FolioDiningPassCredits>()

        // Act
        val result = underTest.mapPassHolders(
            bag = bag,
            menuItems = getFakeMenuItems(),
            hasMealCredits = false,
            hasSnackCredits = false,
            availableCredits = availableCredits,
        )

        // Assert
        assertTrue(result.isEmpty())
    }

    private fun createMapper(
        stringResolver: StringResolver = get(),
    ) {
        underTest = PassHolderUiMapper(
            stringResolver = stringResolver,
        )
    }
}
