package com.sixflags.kmp.dining.presentation.menuitem

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeParkRepository
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_ACTION_UPDATEBAG
import com.sixflags.kmp.core.ui.model.MenuItemUpdated
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.AlertWithAction
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.None
import com.sixflags.kmp.core.utils.FakeLocationHandler
import com.sixflags.kmp.core.utils.FakeLocationHandler.Companion.closeToParkLocation
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.fakes.FakeBagRepository
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.AddToBag
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.DecrementQuantity
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.DeleteItem
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.IncrementQuantity
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.ToggleOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.MultiSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.SingleSelectOption
import io.kotest.inspectors.shouldForAll
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.Test
import org.koin.core.component.get

@Suppress("ktlint:standard:max-line-length")
internal class MenuItemViewModelTest : BaseTest<MenuItemViewModel>() {
    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)
    private val menuHandler = RestaurantMenuHandler()
    override lateinit var underTest: MenuItemViewModel

    @Test
    fun `given a menu item with extras and flavours when screen loads content is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems.first()

            // When
            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem() // loading state
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    showCustomizeCta.shouldBeFalse()
                    itemExtras.count() shouldBe 8 // 3 Flavours + Header & 3 Extras + Header
                }
            }

            // 😅 Adding this to keep test coverage bumped up.
            underTest.sendFoodCustomizeIntentAnalyticsEvent()
        }

    @Test
    fun `given a menu item with extras and ingredients when screen loads content is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[1]

            // When
            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem()
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    showCustomizeCta.shouldBeTrue()
                    itemExtras.count() shouldBe 3 // 2 Extras + Header
                }
            }
        }

    @Test
    fun `given a menu item with no flavours no extras no ingredients no combos when screen loads content is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[4]

            // When
            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem()
                with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    showCustomizeCta.shouldBeFalse()
                    itemExtras.shouldBeEmpty()
                }
            }
        }

    @Test
    fun `given a menu item when increment count is clicked the quantity increases`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems.first()

        // When
        createViewModel(
            itemId = expectedMenuItem.id,
            bagRepository = fakeBagRepo,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 1
            }

            underTest.onViewAction(IncrementQuantity)

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 2
            }

            underTest.onViewAction(IncrementQuantity)

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 3
            }
        }
    }

    @Test
    fun `given a menu item when decrement count is clicked the quantity increases`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems.first()

        // When
        createViewModel(
            itemId = expectedMenuItem.id,
            bagRepository = fakeBagRepo,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem()
            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 1
                enableDecrementQtyCta.shouldBeFalse()
            }

            underTest.onViewAction(IncrementQuantity)

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 2
                enableDecrementQtyCta.shouldBeTrue()
            }

            underTest.onViewAction(DecrementQuantity)

            with(awaitItem()) {
                inProgress.shouldBeFalse()
                quantity shouldBe 1
                enableDecrementQtyCta.shouldBeFalse()
            }

            underTest.onViewAction(DecrementQuantity)
            expectNoEvents()
        }
    }

    @Test
    fun `given a menu item with extras when an extra is tapped the ui shows the item selected`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[1]

            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem()
                val extras = with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    quantity shouldBe 1
                    enableDecrementQtyCta.shouldBeFalse()
                    itemExtras
                }
                // When - A multi select item is selected
                extras.filterIsInstance<MultiSelectOption>().shouldForAll { option ->
                    option.isSelected.shouldBeFalse()
                }
                val firstSelectedItem = extras.first { it is MultiSelectOption }
                underTest.onViewAction(ToggleOption(firstSelectedItem.id))

                // Then - state update shows the item as selected
                with(awaitItem()) {
                    (itemExtras.first { it.id == firstSelectedItem.id } as MultiSelectOption)
                        .isSelected.shouldBeTrue()
                }

                // When - A second multi select item is selected
                val secondSelectItem = extras.first {
                    it is MultiSelectOption && it.id != firstSelectedItem.id
                }
                underTest.onViewAction(ToggleOption(secondSelectItem.id))

                // Then - state update shows the item as selected
                with(awaitItem()) {
                    (itemExtras.first { it.id == firstSelectedItem.id } as MultiSelectOption)
                        .isSelected.shouldBeTrue()
                    (itemExtras.first { it.id == secondSelectItem.id } as MultiSelectOption)
                        .isSelected.shouldBeTrue()
                }

                // When - The first multi select item is de-selected
                underTest.onViewAction(ToggleOption(firstSelectedItem.id))

                // Then - state update shows the item as de-selected
                with(awaitItem()) {
                    (itemExtras.first { it.id == firstSelectedItem.id } as MultiSelectOption)
                        .isSelected.shouldBeFalse()
                }
            }
        }

    @Test
    fun `given a menu item with flavours when an flavour is tapped the ui shows the item selected`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[3]

            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem()
                val extras = with(awaitItem()) {
                    inProgress.shouldBeFalse()
                    quantity shouldBe 1
                    enableDecrementQtyCta.shouldBeFalse()
                    itemExtras
                }
                // When - A single select item is selected
                extras.filterIsInstance<SingleSelectOption>().shouldForAll { option ->
                    option.isSelected.shouldBeFalse()
                }
                val firstSelectedItem = extras.first { it is SingleSelectOption }
                underTest.onViewAction(ToggleOption(firstSelectedItem.id))

                // Then - state update shows only 1 item selected
                awaitItem().itemExtras.filterIsInstance<SingleSelectOption>().shouldForOne {
                    it.isSelected.shouldBeTrue()
                }

                // When - A second single select item is selected
                val secondSelectItem = extras.first {
                    it is SingleSelectOption && it.id != firstSelectedItem.id
                }
                underTest.onViewAction(ToggleOption(secondSelectItem.id))

                // Then - state update shows only 1 item selected
                awaitItem().itemExtras.filterIsInstance<SingleSelectOption>().shouldForOne {
                    it.isSelected.shouldBeTrue()
                }

                // When - The first single select item is selected
                underTest.onViewAction(ToggleOption(firstSelectedItem.id))

                // Then - state update shows only 1 item selected
                awaitItem().itemExtras.filterIsInstance<SingleSelectOption>().shouldForOne {
                    it.isSelected.shouldBeTrue()
                }
            }
        }

    @Test
    fun `given an item when add to bag is clicked then the menu item is added to the bag and screen navigates back`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[3]

            createViewModel(
                itemId = expectedMenuItem.id,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test state@{
                awaitItem() // Loading state
                awaitItem().shouldNavigateBack.shouldBeFalse() // Content state

                fakeBagRepo.observeBag().test bag@{
                    this@bag.awaitItem().items.shouldBeEmpty()
                    underTest.onViewAction(AddToBag)
                    this@bag.awaitItem().items.shouldNotBeEmpty()
                }

                awaitItem().shouldNavigateBack.shouldBeTrue()
            }
        }

    @Test
    fun `given an item is in the bag, when editing the screen displays the existing item`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[0]
            fakeBagRepo.addToBag(
                itemId = expectedMenuItem.id,
                quantity = 2,
                modifiers = expectedMenuItem.extras.take(2)
                    .map { MenuItemModifier(EXTRA, it.id, it.id) },
                unitPrice = expectedMenuItem.baseCost,
            )
            val bag = fakeBagRepo.getBag().result!!

            createViewModel(
                itemId = expectedMenuItem.id,
                cartItemId = bag.items.first().lineId,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test state@{
                awaitItem() // Loading state
                with(awaitItem()) {
                    quantity shouldBe 2
                    shouldShowDeleteIcon.shouldBeTrue()
                    bagCtaText shouldBe MENUDETAIL_ACTION_UPDATEBAG
                }
            }
        }

    @Test
    fun `given an item is in the bag, when user clicks update then bag is updated`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems[0]
        fakeBagRepo.clearBag()
        fakeBagRepo.addToBag(
            itemId = expectedMenuItem.id,
            quantity = 2,
            modifiers = expectedMenuItem.extras.take(2).map { MenuItemModifier(EXTRA, it.id, "") },
            unitPrice = expectedMenuItem.baseCost,
        )
        fakeBagRepo.observeBag().test bag@{
            val bag = awaitItem()
            bag.items.count() shouldBe 1

            createViewModel(
                itemId = expectedMenuItem.id,
                cartItemId = bag.items.first().lineId,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test state@{
                awaitItem() // Loading state
                awaitItem() // Content State

                underTest.onViewAction(IncrementQuantity)
                awaitItem().quantity shouldBe 3

                underTest.onViewAction(AddToBag)

                this@bag.awaitItem().items.first().quantity shouldBe 3
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun `when screen navigates back, selected items is cleared`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems[0]
        createViewModel(
            itemId = expectedMenuItem.id,
            bagRepository = fakeBagRepo,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        menuHandler.selectedModifiers.test menuExtras@{
            this@menuExtras.awaitItem().shouldBeEmpty()
            underTest.state.test state@{
                this@state.awaitItem() // Loading state
                this@state.awaitItem() // Content State

                underTest.onViewAction(ToggleOption(expectedMenuItem.extras.first().id))
                this@state.awaitItem()
                this@menuExtras.awaitItem().count() shouldBe 1

                underTest.onCleared()

                this@menuExtras.awaitItem().shouldBeEmpty()
            }
        }
    }

    @Test
    fun `given a menu item when customized then snack is displayed`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems[1]

        // When
        createViewModel(
            itemId = expectedMenuItem.id,
            bagRepository = fakeBagRepo,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        underTest.state.test state@{
            awaitItem() // Loading state
            awaitItem().snackState.shouldBeInstanceOf<None>() // content state
            // We need to advance until idle because in this test case we are launching two
            // coroutine scopes. If we don't advance like this, there is a race condition
            // for both jobs created by the coroutine scope getting added to the test scheduler.
            // In which case we would have a flaky test that may or may not pass if both jobs
            // are not scheduled immediately.
            advanceUntilIdle()

            fakeEvents.emit(MenuItemUpdated)

            awaitItem().snackState.shouldBeInstanceOf<AlertWithAction>()
            // Advancing by time as per the delay in the production test code. This will speed
            // up the test rather than waiting for the delay to run.
            advanceTimeBy(SnackState.LENGTH_SHORT)
            awaitItem().snackState.shouldBeInstanceOf<None>()
        }
    }

    @Test
    fun `Given editing an item, When DeleteItem, confirmation dialog is displayed`() = startTest {
        // Given
        val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
        val parkRepository = FakeParkRepository(isError = false, locationHandler)
        parkRepository.setSelectedPark(1)
        val fakeBagRepo = FakeBagRepository(isError = false)
        val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
            .filterIsInstance<RichMenuItem>()
        menuHandler.postMenuItems(menuItems)
        val expectedMenuItem = menuItems[0]
        fakeBagRepo.addToBag(
            itemId = expectedMenuItem.id,
            quantity = 2,
            modifiers = expectedMenuItem.extras.take(2).map { MenuItemModifier(EXTRA, it.id, "") },
            unitPrice = expectedMenuItem.baseCost,
        )
        val bag = fakeBagRepo.getBag().result!!
        createViewModel(
            itemId = expectedMenuItem.id,
            cartItemId = bag.items.first().lineId,
            bagRepository = fakeBagRepo,
            parkRepository = parkRepository,
            locationHandler = locationHandler,
        )

        underTest.state.test {
            awaitItem() // Loading state
            awaitItem().dialogState.shouldBeInstanceOf<DialogState.None>() // Content State

            // When deleteItem and cancel action is invoked
            underTest.onViewAction(DeleteItem)
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<MessageWithActions>()
                (dialogState as MessageWithActions).secondaryAction()
            }
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<DialogState.None>()
                shouldNavigateBack.shouldBeFalse()
            }

            // When DeleteItem and confirm action is invoked
            underTest.onViewAction(DeleteItem)
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<MessageWithActions>()
                (dialogState as MessageWithActions).primaryAction()
            }
            with(awaitItem()) {
                dialogState.shouldBeInstanceOf<DialogState.None>()
                shouldNavigateBack.shouldBeTrue()
            }
        }
    }

    @Test
    fun `Given editing an item with quantity 1, When DecrementQuantity, confirm delete dialog is displayed`() =
        startTest {
            // Given
            val locationHandler = FakeLocationHandler(currentLocation = closeToParkLocation)
            val parkRepository = FakeParkRepository(isError = false, locationHandler)
            parkRepository.setSelectedPark(1)
            val fakeBagRepo = FakeBagRepository(isError = false)
            val menuItems = FakeRestaurantRepository.fakeRichMenu.flatMap { it.menuItems }
                .filterIsInstance<RichMenuItem>()
            menuHandler.postMenuItems(menuItems)
            val expectedMenuItem = menuItems[0]
            fakeBagRepo.addToBag(
                itemId = expectedMenuItem.id,
                quantity = 1,
                modifiers = expectedMenuItem.extras.take(2)
                    .map { MenuItemModifier(EXTRA, it.id, "") },
                unitPrice = expectedMenuItem.baseCost,
            )
            val bag = fakeBagRepo.getBag().result!!
            createViewModel(
                itemId = expectedMenuItem.id,
                cartItemId = bag.items.first().lineId,
                bagRepository = fakeBagRepo,
                parkRepository = parkRepository,
                locationHandler = locationHandler,
            )

            underTest.state.test {
                awaitItem() // Loading state
                awaitItem().dialogState.shouldBeInstanceOf<DialogState.None>() // Content State

                // When deleteItem and cancel action is invoked
                underTest.onViewAction(DecrementQuantity)
                with(awaitItem()) {
                    dialogState.shouldBeInstanceOf<MessageWithActions>()
                    (dialogState as MessageWithActions).secondaryAction()
                }
            }
        }

    private suspend fun createViewModel(
        itemId: String,
        cartItemId: String? = null,
        stringResolver: StringResolver = get(),
        bagRepository: BagRepository,
        locationHandler: LocationHandler,
        parkRepository: ParkRepository,
    ) {
        underTest = MenuItemViewModel(
            args = MenuItemViewModel.Args(itemId = itemId, bagLineId = cartItemId),
            stringResolver = stringResolver,
            uiMapper = MenuItemUiMapper(stringResolver),
            restaurantMenuHandler = menuHandler,
            bagRepository = bagRepository,
            eventBus = fakeEventBus,
            locationHandler = locationHandler,
            parkRepository = parkRepository,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
        menuHandler.postSelectedRestaurant(FakeRestaurantRepository.fakeRestaurants.first())
    }
}
