package com.sixflags.kmp.dining.presentation.diningpass

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction.ConfirmSelection
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction.ToggleCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.Test
import org.koin.core.component.get

internal class ApplyCreditViewModelTest : BaseTest<ApplyCreditViewModel>() {

    private val menuHandler = RestaurantMenuHandler()
    private val passHandler = DiningPassHandler()

    override lateinit var underTest: ApplyCreditViewModel

    @Test
    fun `on init, state is updated with pass holders`() = startTest {
        // Given
        val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first().menuItems.filterIsInstance<RichMenuItem>()
        passHandler.postDiningCredits(FakeBagRepository.fakeDiningPassCredits)
        passHandler.postSelectedMeal(
            DiningPassMealUiModel(
                indexedLineItemId = "123//1",
                itemId = fakeMenu.first().id,
                name = "",
                priceText = "",
                hasCreditApplied = false,
                diningPlanLabel = "",
                enableApplyCTA = true,
                creditItemId = "${fakeMenu.first().id}//0",
            ),
        )
        menuHandler.postMenuItems(fakeMenu)

        // When
        createViewModel(
            passRepository = fakePassRepo,
            bagRepository = fakeBagRepo,
        )

        // Then
        underTest.state.test {
            awaitItem() // init

            with(awaitItem()) {
                passHolders.shouldNotBeEmpty()
            }
        }
    }

    @Test
    fun `on selecting a pass holder, state is updated`() = startTest {
        // Given
        val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first().menuItems.filterIsInstance<RichMenuItem>()
        passHandler.postDiningCredits(FakeBagRepository.fakeDiningPassCredits)
        passHandler.postSelectedMeal(
            DiningPassMealUiModel(
                indexedLineItemId = "123//1",
                itemId = fakeMenu.first().id,
                name = "",
                priceText = "",
                hasCreditApplied = false,
                diningPlanLabel = "",
                enableApplyCTA = true,
                creditItemId = "${fakeMenu.first().id}//0",
            ),
        )
        menuHandler.postMenuItems(fakeMenu)

        // When
        createViewModel(
            passRepository = fakePassRepo,
            bagRepository = fakeBagRepo,
        )

        underTest.state.test {
            awaitItem() // init
            val passHolders = awaitItem().passHolders // content

            // When
            underTest.onViewAction(ToggleCredit(itemId = passHolders.first().id))

            // Then
            with(awaitItem()) {
                enableDoneCTA shouldBe true
            }
        }
    }

    @Test
    fun `on confirm selection, state is reset`() = startTest {
        // Given
        val fakePassRepo = FakePassRepository(isError = false, isEmpty = false)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first().menuItems.filterIsInstance<RichMenuItem>()
        passHandler.postDiningCredits(FakeBagRepository.fakeDiningPassCredits)
        passHandler.postSelectedMeal(
            DiningPassMealUiModel(
                indexedLineItemId = "123//1",
                itemId = fakeMenu.first().id,
                name = "",
                priceText = "",
                hasCreditApplied = false,
                diningPlanLabel = "",
                enableApplyCTA = true,
                creditItemId = "${fakeMenu.first().id}//0",
            ),
        )
        menuHandler.postMenuItems(fakeMenu)

        // When
        createViewModel(
            passRepository = fakePassRepo,
            bagRepository = fakeBagRepo,
        )

        underTest.state.test {
            awaitItem() // init
            val passHolders = awaitItem().passHolders // content
            // When
            underTest.onViewAction(ToggleCredit(itemId = passHolders.first().id))
            awaitItem()
            underTest.onViewAction(ConfirmSelection)
            with(awaitItem()) {
                enableDoneCTA.shouldBeFalse()
            }
        }
    }

    private fun createViewModel(
        bagRepository: BagRepository,
        passRepository: PassRepository,
        uiMapper: DiningPassUiMapper = DiningPassUiMapper(
            stringResolver = get(),
        ),
        diningPassHandler: DiningPassHandler = passHandler,
    ) {
        underTest = ApplyCreditViewModel(
            bagRepository = bagRepository,
            passRepository = passRepository,
            uiMapper = uiMapper,
            diningPassHandler = diningPassHandler,
            menuHandler = menuHandler,
        )
    }
}
