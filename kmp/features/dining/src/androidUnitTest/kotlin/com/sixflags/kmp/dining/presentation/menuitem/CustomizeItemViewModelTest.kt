package com.sixflags.kmp.dining.presentation.menuitem

import app.cash.turbine.test
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.model.Event
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.core.test.FakeEventBus
import com.sixflags.kmp.core.test.fakes.FakeRestaurantRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.model.MenuItemUpdated
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ResetSelection
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ToggleItem
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.Update
import io.kotest.inspectors.shouldForAll
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.advanceUntilIdle
import org.koin.core.component.get
import kotlin.test.Test

internal class CustomizeItemViewModelTest : BaseTest<CustomizeItemViewModel>() {

    private val fakeEvents = MutableSharedFlow<Event>()
    private val fakeEventBus = FakeEventBus(fakeEvents)
    private val menuHandler = RestaurantMenuHandler()
    override lateinit var underTest: CustomizeItemViewModel

    @Test
    fun `on screen load all ingredients are selected`() = startTest {
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first()
        val fakeMenuItem = fakeMenu.menuItems[1] as RichMenuItem
        menuHandler.postMenuItems(fakeMenu.menuItems as List<RichMenuItem>)
        menuHandler.postDeselectedIngredients(emptyList())
        createViewModel(
            itemId = fakeMenuItem.id,
        )

        advanceUntilIdle()

        underTest.state.test {
            awaitItem().items.shouldForAll { option ->
                option.isSelected.shouldBeTrue()
            }
        }
    }

    @Test
    fun `when item is toggled the ui updates`() = startTest {
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first()
        val fakeMenuItem = fakeMenu.menuItems[1] as RichMenuItem
        menuHandler.postDeselectedIngredients(emptyList())
        menuHandler.postMenuItems(fakeMenu.menuItems as List<RichMenuItem>)
        createViewModel(
            itemId = fakeMenuItem.id,
        )

        advanceUntilIdle()

        underTest.state.test {
            val items = awaitItem().items

            items.shouldForAll { option ->
                option.isSelected.shouldBeTrue()
            }

            underTest.onViewAction(ToggleItem(items.first().id))
            awaitItem().items.forEachIndexed { index, option ->
                if (index == 0) {
                    option.isSelected.shouldBeFalse()
                } else {
                    option.isSelected.shouldBeTrue()
                }
            }

            underTest.onViewAction(ToggleItem(items.first().id))
            awaitItem().items.forEachIndexed { index, option ->
                if (index == 0) {
                    option.isSelected.shouldBeTrue()
                } else {
                    option.isSelected.shouldBeTrue()
                }
            }
        }
    }

    @Test
    fun `when update is clicked, event bus sends update event`() = startTest {
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first()
        val fakeMenuItem = fakeMenu.menuItems[1] as RichMenuItem
        menuHandler.postDeselectedIngredients(emptyList())
        menuHandler.postMenuItems(fakeMenu.menuItems as List<RichMenuItem>)
        createViewModel(
            itemId = fakeMenuItem.id,
        )

        fakeEventBus.getEvents().test event@{
            underTest.state.test state@{
                this@state.awaitItem() // init state
                this@state.awaitItem() // init menu item
                underTest.onViewAction(Update)
                this@event.awaitItem().shouldBeInstanceOf<MenuItemUpdated>()
            }
        }
    }

    @Test
    fun `given screen displays when ResetSelection items are reset`() = startTest {
        val fakeMenu = FakeRestaurantRepository.fakeRichMenu.first()
        val fakeMenuItem = fakeMenu.menuItems[1] as RichMenuItem
        menuHandler.postDeselectedIngredients(emptyList())
        menuHandler.postMenuItems(fakeMenu.menuItems as List<RichMenuItem>)
        createViewModel(
            itemId = fakeMenuItem.id,
        )

        advanceUntilIdle()

        underTest.state.test {
            val items = awaitItem().items

            items.shouldForAll { option -> option.isSelected.shouldBeTrue() }

            underTest.onViewAction(ToggleItem(items.first().id))
            awaitItem().items.forEachIndexed { index, option ->
                if (index == 0) {
                    option.isSelected.shouldBeFalse()
                } else {
                    option.isSelected.shouldBeTrue()
                }
            }

            underTest.onViewAction(ResetSelection)
            awaitItem().items.shouldForAll { option -> option.isSelected.shouldBeTrue() }
        }
    }

    private suspend fun createViewModel(
        itemId: String,
        stringResolver: StringResolver = get(),
    ) {
        underTest = CustomizeItemViewModel(
            args = CustomizeItemViewModel.Args(itemId),
            restaurantMenuHandler = menuHandler,
            uiMapper = MenuItemUiMapper(stringResolver),
            eventBus = fakeEventBus,
            analyticsHandler = AnalyticsHandler(emptyList()),
        )
        menuHandler.postSelectedRestaurant(FakeRestaurantRepository.fakeRestaurants.first())
    }
}
