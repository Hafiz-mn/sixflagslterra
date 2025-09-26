package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagDiningCredit
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.NONE
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.core.component.get

internal class DiningPassUiMapperTest : BaseTest<DiningPassUiMapper>() {

    override lateinit var underTest: DiningPassUiMapper

    @Test
    fun `when mapped only menu items with dining plans are returned`() = startTest {
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()

        createMapper()

        val result = underTest.mapBag(
            bag = fakeBag,
            menuItems = fakeMenu,
            hasMealCredits = true,
            hasSnackCredits = true,
        )

        result.count() shouldBe 2
        result.first().hasCreditApplied.shouldBeTrue()
        result.last().hasCreditApplied.shouldBeFalse()
    }

    @Test
    fun `when mapped credits are linked to their holders`() = startTest {
        // Given
        val fakeFolios = FakePassRepository.fakeFolios
        val fakeCredits = FakeBagRepository.fakeDiningPassCredits
        createMapper()

        // When
        with(underTest.mapCreditsToHolders(fakeFolios, fakeCredits, MEAL)) {
            count() shouldBe 1
        }

        // When
        with(underTest.mapCreditsToHolders(fakeFolios, fakeCredits, SNACK)) {
            count() shouldBe 2
        }

        // When
        with(underTest.mapCreditsToHolders(fakeFolios, fakeCredits, NONE)) {
            shouldBeEmpty()
        }
    }

    private fun createMapper() {
        underTest = DiningPassUiMapper(
            stringResolver = get(),
        )
    }
}

private val fakeBag = Bag(
    items = listOf(
        // item1 has MEAL dining plan
        BagLineItem(
            lineId = "line1",
            itemId = "item1",
            quantity = 1,
            modifierIds = emptyList(),
            subTotal = 13.99,
        ),
        // item2 has no dining plan
        BagLineItem(
            lineId = "line2",
            itemId = "item2",
            quantity = 1,
            modifierIds = emptyList(),
            subTotal = 13.99,
        ),
        // item3 has SNACK dining plan
        BagLineItem(
            lineId = "line3",
            itemId = "item3",
            quantity = 1,
            modifierIds = emptyList(),
            subTotal = 13.99,
        ),
        BagLineItem(
            lineId = "line4",
            itemId = "unknown-id",
            quantity = 1,
            modifierIds = emptyList(),
            subTotal = 13.99,
        ),
    ),
    addedCredits = listOf(
        BagDiningCredit(
            creditId = "abcd",
            folioId = "folio1",
            indexedLineItemId = "line1//1",
            creditType = MEAL,
            creditItemId = "line1//1",
        ),
    ),
)
