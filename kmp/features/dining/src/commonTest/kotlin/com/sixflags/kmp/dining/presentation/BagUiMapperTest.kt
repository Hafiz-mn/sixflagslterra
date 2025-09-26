package com.sixflags.kmp.dining.presentation

import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.BagDiningCredit
import com.sixflags.kmp.core.domain.restaurant.model.BagLineItem
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_NOINGREDIENT
import com.sixflags.kmp.dining.presentation.bag.BagUiMapper
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.test.get
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class BagUiMapperTest : BaseTest<BagUiMapper>() {

    override lateinit var underTest: BagUiMapper

    @Test
    fun `given a bag when mapped correct data is returned`() = startTest {
        // Given
        createMapper()
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()

        val fakeMenuItem = fakeMenu[1]
        val fakeBag = Bag(
            items = listOf(
                BagLineItem(
                    lineId = "1234",
                    itemId = fakeMenuItem.id,
                    quantity = 1,
                    modifierIds = fakeMenuItem.ingredients.take(1).map { it.id },
                    subTotal = 10.00,
                ),
            ),
            addedCredits = listOf(
                BagDiningCredit(
                    creditType = DiningPlanType.MEAL,
                    creditId = "1234",
                    folioId = "folio1",
                    indexedLineItemId = "2323re23",
                    creditItemId = "${fakeMenuItem.id}//0",
                ),
                BagDiningCredit(
                    creditType = DiningPlanType.SNACK,
                    creditId = "1234",
                    folioId = "folio1",
                    indexedLineItemId = "2323re23",
                    creditItemId = "${fakeMenuItem.id}//1",
                ),
            ),
        )

        val result = underTest.mapBagItems(fakeBag, fakeMenu)
        with(result.first()) {
            captions.count() shouldBe 1
            captions.first() shouldBe BAG_CONTENT_NOINGREDIENT
            diningPlanText shouldBe null
        }
    }

    private fun createMapper() {
        underTest = BagUiMapper(
            stringResolver = get(),
        )
    }
}
