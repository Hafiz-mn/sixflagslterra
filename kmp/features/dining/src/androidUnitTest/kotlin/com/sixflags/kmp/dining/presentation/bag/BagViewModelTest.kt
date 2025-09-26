package com.sixflags.kmp.dining.presentation.bag

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakePassRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.closeToParkLocation
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.CancelRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ConfirmRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.DecreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.IncreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ReloadTotals
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeEmpty
import org.junit.Test
import org.koin.test.get

@Suppress("ktlint:standard:max-line-length")
internal class BagViewModelTest : BaseTest<BagViewModel>() {

    private val menuHandler = RestaurantMenuHandler()
    override lateinit var underTest: BagViewModel

    @Test
    fun `on init, totals are retrieved and displayed`() = startTest {
        // Given
        initViewModelWithData()
        underTest.state.test {
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeTrue()
                orderTotals.error.shouldBeNull()
                bagItems.shouldBeEmpty()
            }
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeTrue()
                orderTotals.error.shouldBeNull()
                bagItems.shouldNotBeEmpty()
            }
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeFalse()
                orderTotals.error.shouldBeNull()
                orderTotals.grandTotalText.shouldNotBeEmpty()
                bagItems.count() shouldBe 1
            }
        }
    }

    @Test
    fun `given api fails, when screen loads then error is displayed`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepo = FakeParkRepository(isError = false, locationHandler)
        parkRepo.setSelectedPark(1)
        val restRepo = FakeRestaurantRepository(isError = false)
        val bagRepo = FakeBagRepository(isError = true)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        bagRepo.addToBag(
            itemId = menuItems.first().id,
            quantity = 1,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )

        createViewModel(
            restId = 1277,
            parkRepository = parkRepo,
            bagRepository = bagRepo,
            restaurantRepository = restRepo,
            passRepository = FakePassRepository(isError = false, isEmpty = false, folioDao = null),
            locationHandler = locationHandler,
        )

        underTest.state.test {
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeTrue()
                orderTotals.error.shouldBeNull()
                bagItems.shouldBeEmpty()
            }
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeTrue()
                orderTotals.error.shouldBeNull()
                bagItems.shouldNotBeEmpty()
            }
            with(awaitItem()) {
                orderTotals.inProgress.shouldBeFalse()
                orderTotals.error.shouldNotBeNull()
                bagItems.count() shouldBe 1
            }
        }
    }

    @Test
    fun `given a menu is displayed when an item is increased the quantity updates on screen`() =
        startTest {
            // Given
            initViewModelWithData()
            underTest.state.test {
                awaitItem() // Loading state
                val items = awaitItem().bagItems
                items.first().quantity shouldBe 1

                awaitItem() // Totals updated state
                underTest.onViewAction(IncreaseItemQuantity(items.first().lineId))

                awaitItem().bagItems.first().quantity shouldBe 2
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given a menu item has quantity 1 when an item is decreased then the delete dialog is displayed`() =
        startTest {
            // Given
            initViewModelWithData()
            underTest.state.test {
                awaitItem() // Loading state
                val items = awaitItem().bagItems
                items.first().quantity shouldBe 1

                underTest.onViewAction(DecreaseItemQuantity(items.first().lineId))

                with(awaitItem()) {
                    bagItems.first().quantity shouldBe 1
                    showConfirmRemoveDialog.shouldBeTrue()
                }

                underTest.onViewAction(CancelRemoveItem)
                with(awaitItem()) {
                    bagItems.first().quantity shouldBe 1
                    showConfirmRemoveDialog.shouldBeFalse()
                }
            }
        }

    @Test
    fun `given a menu item has quantity greater than 1 when an item is decreased then the delete dialog is displayed`() =
        startTest {
            initViewModelWithData(itemQty = 2)
            underTest.state.test {
                awaitItem() // Loading state
                val items = awaitItem().bagItems
                items.first().quantity shouldBe 2
                awaitItem() // Totals updated state
                underTest.onViewAction(DecreaseItemQuantity(items.first().lineId))

                with(awaitItem()) {
                    bagItems.first().quantity shouldBe 1
                    showConfirmRemoveDialog.shouldBeFalse()
                }
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given a menu item has quantity 1 when user removes that item then screen navigates back`() =
        startTest {
            initViewModelWithData(itemQty = 1)
            underTest.state.test {
                awaitItem() // Loading state
                val items = awaitItem().bagItems
                items.first().quantity shouldBe 1
                awaitItem() // Totals updated state
                underTest.onViewAction(DecreaseItemQuantity(items.first().lineId))

                with(awaitItem()) {
                    bagItems.first().quantity shouldBe 1
                    showConfirmRemoveDialog.shouldBeTrue()
                    shouldNavigateBack.shouldBeFalse()
                }

                underTest.onViewAction(ConfirmRemoveItem)

                with(awaitItem()) {
                    showConfirmRemoveDialog.shouldBeFalse()
                }

                with(awaitItem()) {
                    shouldNavigateBack.shouldBeTrue()
                    bagItems.shouldBeEmpty()
                }
                cancelAndConsumeRemainingEvents()
            }
        }

    @Test
    fun `given total load failed, when retry, reload is displayed`() = startTest {
        val bagRepo = FakeBagRepository(isError = false)
        initViewModelWithData(1, bagRepo)

        underTest.state.test {
            awaitItem()
            awaitItem()
            awaitItem()

            bagRepo.isError = true
            underTest.onViewAction(ReloadTotals)
            awaitItem() // loading state
            awaitItem().orderTotals.error.shouldNotBeNull()

            bagRepo.isError = false
            underTest.onViewAction(ReloadTotals)
            awaitItem() // loading state
            awaitItem().orderTotals.error.shouldBeNull()
        }
    }

    private suspend fun initViewModelWithData(
        itemQty: Int = 1,
        bagRepository: BagRepository = FakeBagRepository(isError = false),
    ) {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepo = FakeParkRepository(isError = false, locationHandler)
        parkRepo.setSelectedPark(1)
        val restRepo = FakeRestaurantRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        bagRepository.addToBag(
            itemId = menuItems.first().id,
            quantity = itemQty,
            modifiers = emptyList(),
            unitPrice = 9.99,
        )

        createViewModel(
            restId = 1277,
            parkRepository = parkRepo,
            bagRepository = bagRepository,
            restaurantRepository = restRepo,
            passRepository = FakePassRepository(isError = false, isEmpty = false, folioDao = null),
            locationHandler = locationHandler,
        )
    }

    private fun createViewModel(
        restId: Int,
        parkRepository: ParkRepository,
        bagRepository: BagRepository,
        restaurantRepository: RestaurantRepository,
        passRepository: PassRepository,
        restaurantMenuHandler: RestaurantMenuHandler = menuHandler,
        stringResolver: StringResolver = get(),
        uiMapper: BagUiMapper = BagUiMapper(stringResolver = stringResolver),
        locationHandler: LocationHandler,
    ) {
        underTest = BagViewModel(
            args = BagViewModel.Args(restId),
            parkRepository = parkRepository,
            bagRepository = bagRepository,
            restaurantMenuHandler = restaurantMenuHandler,
            uiMapper = uiMapper,
            restaurantRepository = restaurantRepository,
            stringResolver = stringResolver,
            passRepository = passRepository,
            locationHandler = locationHandler,
            dateTimeProvider = get(),
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
    }
}
